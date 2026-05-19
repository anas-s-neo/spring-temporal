#!/bin/bash

BASE_URL="http://localhost:9191/travel"

# Step 1: SIGNUP
echo "=== STEP 1: SIGNUP ==="
SIGNUP_RESP=$(curl -s -X POST $BASE_URL/signup \
  -H "Content-Type: application/json" \
  -d '{"type":"SIGNUP","userId":"kimi","password":"password123"}')
echo "$SIGNUP_RESP"
USER_ID=$(echo "$SIGNUP_RESP" | grep -o '"userId":"[^"]*' | head -1 | cut -d'"' -f4)
echo "User ID: $USER_ID"

# Step 2: LOGIN
echo -e "\n=== STEP 2: LOGIN ==="
curl -s -X POST $BASE_URL/login \
  -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"kimi","password":"password123"}'
echo ""

# Step 3: START BOOKING
echo -e "\n=== STEP 3: START BOOKING ==="
curl -s -X POST $BASE_URL/execute \
  -H "Content-Type: application/json" \
  -d "{
    \"type\":\"START\",
    \"userId\":\"$USER_ID\",
    \"details\":{
      \"userId\":\"$USER_ID\",
      \"destination\":\"Belgium\",
      \"travelDate\":\"2026-10-26\"
    }
  }"
echo ""

# Step 4: CONFIRM
echo -e "\n=== STEP 4: CONFIRM ==="
curl -s -X POST $BASE_URL/execute \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"CONFIRM\",\"userId\":\"$USER_ID\"}"
echo ""

# Step 5: LOGOUT
echo -e "\n=== STEP 5: LOGOUT ==="
curl -s -X POST $BASE_URL/logout \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"LOGOUT\",\"userId\":\"$USER_ID\"}"
echo ""

echo -e "\n Complete flow test finished!"
