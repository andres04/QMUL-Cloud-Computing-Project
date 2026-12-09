#!/bin/bash
# One-off setup that prepares the GKE cluster to run the app and
# connect securely to Cloud SQL. Run from Cloud Shell.

# Point kubectl at our cluster so the commands below run against it
gcloud container clusters get-credentials bag-cluster --zone=europe-west2-a

# Create a dedicated Google service account that is only allowed to
# connect to Cloud SQL, rather than giving the pods broad permissions
gcloud iam service-accounts create bag-sql-client
gcloud projects add-iam-policy-binding bag-inventory-23235 \
  --member=serviceAccount:bag-sql-client@bag-inventory-23235.iam.gserviceaccount.com \
  --role=roles/cloudsql.client

# Create a Kubernetes service account for the pods and link it to the
# Google account above (Workload Identity), so no key files are needed
kubectl create serviceaccount bag-ksa
gcloud iam service-accounts add-iam-policy-binding \
  bag-sql-client@bag-inventory-23235.iam.gserviceaccount.com \
  --role=roles/iam.workloadIdentityUser \
  --member="serviceAccount:bag-inventory-23235.svc.id.goog[default/bag-ksa]"
kubectl annotate serviceaccount bag-ksa \
  iam.gke.io/gcp-service-account=bag-sql-client@bag-inventory-23235.iam.gserviceaccount.com

# Store the database login and Django secret key as a Kubernetes Secret.
# The app connects as the restricted ecommerce_app role, not the admin.
# Replace CHANGE_ME with the real password when running this.
kubectl create secret generic bag-db-secret \
  --from-literal=DB_USER=ecommerce_app \
  --from-literal=DB_PASSWORD=CHANGE_ME \
  --from-literal=SECRET_KEY=$(openssl rand -hex 32)