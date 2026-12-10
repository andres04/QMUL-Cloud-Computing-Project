from django.core.management import call_command
from rest_framework import permissions, status, viewsets
from rest_framework.decorators import action
from rest_framework.response import Response
from .models import Product, Cart, CartItem, Order, OrderItem, Stock
from .permissions import ProductRolePermission
from .serializers import ProductSerializer, CartSerializer, OrderSerializer
from django.shortcuts import get_object_or_404
from django.db import transaction, models
from django.db.models import Q
from decimal import Decimal



class ProductViewSet(viewsets.ModelViewSet):
    queryset = Product.objects.all().order_by('-updated_at')
    serializer_class = ProductSerializer
    permission_classes = [ProductRolePermission]

    filterset_fields = ['size', 'color', 'leather', 'condition']
    search_fields = ['title','color','condition']   
    ordering_fields = ['price', 'size', 'created_at']

    def perform_create(self, serializer):
        product = serializer.save(owner=self.request.user)
        stock_qty = self.request.data.get('stock')
        if stock_qty is not None:
            try:
                stock_qty = int(stock_qty)
                Stock.objects.update_or_create(
                    product=product,
                    defaults={'merchant': self.request.user, 'quantity': stock_qty}
                )
            except ValueError:
                pass

    def perform_update(self, serializer):
        product = serializer.save()
        if not product.owner and self.request.user and self.request.user.is_authenticated:
            product.owner = self.request.user
            product.save(update_fields=['owner'])

        stock_qty = self.request.data.get('stock')
        if stock_qty is not None:
            try:
                stock_qty = int(stock_qty)
                Stock.objects.update_or_create(
                    product=product,
                    defaults={'merchant': self.request.user if self.request.user.is_authenticated else product.owner, 'quantity': stock_qty}
                )
            except ValueError:
                pass

    def destroy(self, request, *args, **kwargs):
        product = self.get_object()
        has_orders = OrderItem.objects.filter(
            models.Q(product=product) | models.Q(product_title__iexact=product.title)
        ).exists()

        if has_orders:
            # Prevent hard deletion to preserve order history and foreign key integrity
            stock_rec, _ = Stock.objects.get_or_create(
                product=product,
                defaults={'merchant': product.owner or request.user, 'quantity': 0}
            )
            stock_rec.quantity = 0
            stock_rec.save()
            return Response(
                {'detail': 'Product has active order history and cannot be deleted. It has been deactivated (Stock set to 0).'},
                status=status.HTTP_200_OK
            )
        return super().destroy(request, *args, **kwargs)

    @action(detail=False, methods=['post'], permission_classes=[permissions.IsAdminUser])
    def sync(self, request):
        call_command('sync_inventory')
        return Response(
            {'status': 'synced', 'total_products': Product.objects.count()},
            status=status.HTTP_200_OK
        )

class CartViewSet(viewsets.ViewSet):
    permission_classes = [permissions.IsAuthenticated]

    def _get_cart(self, user):
        cart, _ = Cart.objects.get_or_create(user=user)
        return cart

    def list(self, request):
        cart = self._get_cart(request.user)
        serializer = CartSerializer(cart)
        return Response(serializer.data)

    @action(detail=False, methods=['post'])
    def add(self, request):
        product_id = request.data.get('product_id')
        quantity = int(request.data.get('quantity', 1))

        if not product_id or quantity < 1:
            return Response({'error': 'Valid product-id and quantity >=1 are required.'}, status=status.HTTP_400_BAD_REQUEST)

        product = get_object_or_404(Product, id=product_id)        
        cart = self._get_cart(request.user)

        item, created = CartItem.objects.get_or_create(cart=cart, product=product, defaults={'quantity': quantity})
        if not created:
            item.quantity += quantity
            item.save()
        return Response(CartSerializer(cart).data, status = status.HTTP_200_OK)


    @action(detail = False, methods = ['patch'], url_path = 'update-item')
    def update_item(self, request):
        product_id = request.data.get('product_id')
        quantity = int(request.data.get('quantity', 1))

        cart = self._get_cart(request.user)
        item = get_object_or_404(CartItem, cart=cart, product_id=product_id)

        if quantity <= 0:
            item.delete()
        else:
            item.quantity = quantity
            item.save()

        return Response(CartSerializer(cart).data, status=status.HTTP_200_OK)

    @action(detail = False, methods = ['delete'], url_path='remove/(?P<product_id>[^/.]+)')
    def remove_item(self, request, product_id=None):
        cart = self._get_cart(request.user)
        item = get_object_or_404(CartItem, cart=cart, product_id = product_id)
        item.delete()

        return Response(CartSerializer(cart).data, status=status.HTTP_200_OK)

    @action(detail=False, methods=['delete'])
    def clear(self, request):
        cart = self._get_cart(request.user)
        cart.items.all().delete()
        return Response(CartSerializer(cart).data, status=status.HTTP_200_OK)

    @action(detail=False, methods=['post'])
    def checkout(self, request):
        cart = self._get_cart(request.user)
        cart_items = list(cart.items.select_related('product'))

        if not cart_items:
            return Response({'error':'Cart is empty'}, status=status.HTTP_400_BAD_REQUEST)
        shipping_address = request.data.get('shipping_address', '')

        with transaction.atomic():
            total = Decimal('0.00')
            order = Order.objects.create(user=request.user, status=Order.Status.PENDING, shipping_address=shipping_address)

            order_items = []
            for item in cart_items:
                unit_price = item.product.price if item.product.price is not None else Decimal('0.00')
                total += unit_price * item.quantity

                # Deduct stock for product in Stock table
                stock_rec, _ = Stock.objects.get_or_create(
                    product=item.product,
                    defaults={'merchant': item.product.owner or request.user, 'quantity': 10}
                )
                stock_rec.quantity = max(0, stock_rec.quantity - item.quantity)
                stock_rec.save()

                order_items.append(OrderItem(
                    order=order,
                    product=item.product,
                    product_title=item.product.title,
                    price_at_purchase=unit_price,
                    quantity=item.quantity,
                ))

            OrderItem.objects.bulk_create(order_items)
            order.total_price = total
            order.save(update_fields=['total_price'])

            cart.items.all().delete()
        return Response(OrderSerializer(order).data, status=status.HTTP_201_CREATED)

    

class OrderViewSet(viewsets.ModelViewSet):
    serializer_class= OrderSerializer
    permission_classes = [permissions.IsAuthenticated]
    http_method_names = ['get', 'post', 'head', 'options']

    def get_queryset(self):
        user = self.request.user
        user_role = str(getattr(user, 'role', '')).lower()
        if user.is_superuser or user_role in ['superuser', 'merchant']:
            return Order.objects.all().prefetch_related('items').order_by('-created_at')
        return Order.objects.filter(user=user).prefetch_related('items').order_by('-created_at')

    def update(self, request, *args, **kwargs):
        if not (request.user.is_superuser or getattr(request.user, 'role', None) == 'superuser'):
            return Response({
                'error':'Only Superuser can update order Status'
            }, status=status.HTTP_403_FORBIDDEN)
        return super().update(request, *args, **kwargs)

    