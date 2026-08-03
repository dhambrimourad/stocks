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
  -d '{"name":"Bob Example","address":"2 Main St","phoneNumber":"555-5678","email":"bob@example.com"}')
CUSTOMER_ID=$(echo "$CUSTOMER_JSON" | extract id)
echo "customerId=$CUSTOMER_ID"
echo

echo "=== Create product A: Gadget, qty 5 (order will request 3 -> should succeed) ==="
A_JSON=$(curl -s -X POST http://localhost:8082/api/products -H 'Content-Type: application/json' -d '{"name":"Gadget","quantity":5}')
echo "$A_JSON"
A_ID=$(echo "$A_JSON" | extract id)
echo "productA=$A_ID"
echo

echo "=== Create product B: Gizmo, qty 2 (order will request 10 -> should fail) ==="
B_JSON=$(curl -s -X POST http://localhost:8082/api/products -H 'Content-Type: application/json' -d '{"name":"Gizmo","quantity":2}')
echo "$B_JSON"
B_ID=$(echo "$B_JSON" | extract id)
echo "productB=$B_ID"
echo

echo "=== Place order: A qty 3 (fits), B qty 10 (does not fit) -> expect overall REJECTED ==="
ORDER_JSON=$(curl -s -X POST http://localhost:8083/api/orders -H 'Content-Type: application/json' \
  -d "{\"customerId\":\"$CUSTOMER_ID\",\"items\":[{\"productId\":\"$A_ID\",\"quantity\":3},{\"productId\":\"$B_ID\",\"quantity\":10}]}")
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
echo "Final order state:"
echo "$STATUS_JSON"
echo

echo "=== Waiting a moment for compensation (release) to be processed ==="
sleep 3

echo "=== Product A quantity (expect back to 5 after compensation released the reservation) ==="
curl -s http://localhost:8082/api/products/$A_ID
echo
echo

echo "=== Product B quantity (expect still 2, was never reserved) ==="
curl -s http://localhost:8082/api/products/$B_ID
echo
echo
