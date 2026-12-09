# Using the slim Python image to keep the container small
FROM python:3.12-slim

# Everything for the app goes in /app inside the container
WORKDIR /app

# Install dependencies before copying the code, so Docker can reuse
# this layer and rebuilds don't reinstall everything each time.
# psycopg[binary] bundles the PostgreSQL client library, which the
# slim image doesn't include
COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt gunicorn "psycopg[binary]"

# Now bring in the actual project code
COPY . .


RUN python manage.py collectstatic --noinput

# Django will be listening on 8000
EXPOSE 8000

# runserver is only for development, so gunicorn serves the app here.
# 2 worker processes with 2 threads each, so a pod serves 4 requests at once.
# Kept low so 5 pods x 4 = 20 DB connections stays under Cloud SQL's limit
CMD ["gunicorn", "ecommerce.wsgi:application", "--bind", "0.0.0.0:8000", "--workers", "2", "--threads", "2", "--timeout", "30"]
