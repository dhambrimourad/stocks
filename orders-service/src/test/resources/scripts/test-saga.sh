#!/bin/bash
set -e

kubectl -n dev port-forward svc/customers-service 8081:8081 > /tmp/pf-customers.log 2>&1 &
PF1=$!
kubectl -n dev port-forward svc/products-service 8082:8082 > /tmp/pf-products.log 2>&1 &
PF2=$!
kubectl -n dev port-forward svc/orders-service 8083:8083 > /tmp/pf-orders.log 2>&1 &
PF3=$!

cleanup() { kill "$PF1" "$PF2" "$PF3" 2>/dev/null; }
trap cleanup EXIT

sleep 5

extract() { python3 -c "import json,sys; print(json.loads(sys.stdin.read())['$1'])"; }

echo "=== Create customer ==="
CUSTOMER_JSON=$(curl -s -X POST http://localhost:8081/api/customers -H 'Content-Type: application/json' \
  -d '{"name":"Alice Example","address":"1 Main St","phoneNumber":"555-1234","email":"alice@example.com"}')
echo "$CUSTOMER_JSON"
CUSTOMER_ID=$(echo "$CUSTOMER_JSON" | extract id)
echo "customerId=$CUSTOMER_ID"
echo

echo "=== Create product (Widget, qty 5) ==="
PRODUCT_JSON=$(curl -s -X POST http://localhost:8082/api/products -H 'Content-Type: application/json' \
  -d '{"name":"Widget","quantity":5}')
echo "$PRODUCT_JSON"
PRODUCT_ID=$(echo "$PRODUCT_JSON" | extract id)
echo "productId=$PRODUCT_ID"
echo

echo "=== Place order for qty 3 (expect CONFIRMED) ==="
ORDER_JSON=$(curl -s -X POST http://localhost:8083/api/orders -H 'Content-Type: application/json' \
  -d "{\"customerId\":\"$CUSTOMER_ID\",\"items\":[{\"productId\":\"$PRODUCT_ID\",\"quantity\":3}]}")
echo "$ORDER_JSON"
ORDER_ID=$(echo "$ORDER_JSON" | extract id)
echo "orderId=$ORDER_ID"
echo

echo "=== Poll order status ==="
for i in $(seq 1 15); do
  STATUS_JSON=$(curl -s http://localhost:8083/api/orders/$ORDER_ID)
  STATUS=$(echo "$STATUS_JSON" | extract status)
  echo "attempt $i: status=$STATUS"
  if [ "$STATUS" != "PENDING" ]; then break; fi
  sleep 1
done
echo "$STATUS_JSON"
echo

echo "=== Product quantity after confirm (expect 2) ==="
curl -s http://localhost:8082/api/products/$PRODUCT_ID
echo
echo

echo "=== Place order for qty 10 (expect REJECTED, only 2 left) ==="
ORDER2_JSON=$(curl -s -X POST http://localhost:8083/api/orders -H 'Content-Type: application/json' \
  -d "{\"customerId\":\"$CUSTOMER_ID\",\"items\":[{\"productId\":\"$PRODUCT_ID\",\"quantity\":10}]}")
echo "$ORDER2_JSON"
ORDER2_ID=$(echo "$ORDER2_JSON" | extract id)
echo "order2Id=$ORDER2_ID"
echo

echo "=== Poll order2 status ==="
for i in $(seq 1 15); do
  STATUS2_JSON=$(curl -s http://localhost:8083/api/orders/$ORDER2_ID)
  STATUS2=$(echo "$STATUS2_JSON" | extract status)
  echo "attempt $i: status=$STATUS2"
  if [ "$STATUS2" != "PENDING" ]; then break; fi
  sleep 1
done
echo "$STATUS2_JSON"
echo

echo "=== Product quantity after reject (expect still 2) ==="
curl -s http://localhost:8082/api/products/$PRODUCT_ID
echo
echo

echo "=== Orders for customer ==="
curl -s http://localhost:8083/api/orders/customer/$CUSTOMER_ID
echo
