from django.contrib import admin
from django.utils.html import format_html
from accounts.models import User
from .models import Product, Cart, CartItem, Order, OrderItem
from django.db.models import Sum

@admin.register(Product)
class ProductAdmin(admin.ModelAdmin):
    list_display = (
        'id',
        'image_preview',
        'title',
        'size',
        'color',
        'leather',
        'condition',
        'formatted_price',
        'owner',
    )
    list_display_links = ('id', 'title')
    list_editable = ('owner',)  # Lets superuser reassign merchants directly from the list table
    list_filter = ('owner', 'size', 'color', 'leather', 'condition')
    search_fields = ('title', 'color', 'leather', 'owner__username')
    list_per_page = 33  # Matches your 33-per-merchant split cleanly!
    ordering = ('id',)

    def formfield_for_foreignkey(self, db_field, request, **kwargs):
        # Order owner dropdown cleanly by role and username
        if db_field.name == 'owner':
            kwargs['queryset'] = User.objects.order_by('role', 'username')
        return super().formfield_for_foreignkey(db_field, request, **kwargs)

    @admin.display(description='Photo')
    def image_preview(self, obj):
        if obj.image:
            return format_html(
                '<img src="{}" style="width:48px; height:48px; object-fit:cover; border-radius:4px;" />',
                obj.image,
            )
        return '—'

    @admin.display(description='Price', ordering='price')
    def formatted_price(self, obj):
        if obj.price is not None:
            return f"${obj.price:,.2f}"
        return 'N/A'



class CartItemInline(admin.TabularInline):
    model = CartItem
    extra = 0
    readonly_fields = ('product', 'quantity', 'subtotal')

@admin.register(Cart)
class CartAdmin(admin.ModelAdmin):
    list_display = ('id', 'user', 'total_items', 'total_price', 'updated_at')
    inlines = [CartItemInline]


class OrderItemInline(admin.TabularInline):
    model = OrderItem
    extra = 0
    readonly_fields = ('product', 'price_at_purchase', 'quantity', 'subtotal')

@admin.register(Order)
class OrderAdmin(admin.ModelAdmin):
    list_display = ('id', 'user','status', 'total_items', 'total_price','shipping_address', 'created_at')
    list_filter = ('created_at','status')
    list_editable = ('status',)
    search_fields = ('user__username','shipping_address')
    inlines = [OrderItemInline]

    @admin.display(description='Items')
    def total_items(self, obj):
        return obj.items.aggregate(total=Sum('quantity'))['total'] or 0
