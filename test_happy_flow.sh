#!/bin/bash

BASE_URL="http://localhost:9191/api/travel"


echo "Flow started"

# ═══ STEP 1: SIGNUP ═══
echo "━━━ STEP 1: SIGNUP ━━━"
SIGNUP_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{"type":"SIGNUP","userId":"honey badger","password":"ferrari123"}')
echo "$SIGNUP_RESP" | python3 -m json.tool 2>/dev/null || echo "$SIGNUP_RESP"
USER_ID=$(echo "$SIGNUP_RESP" | grep -o '"userId":"[^"]*' | head -1 | cut -d'"' -f4)

if [ -n "$USER_ID" ]; then
    echo " Signup successful - UserID: $USER_ID"
else
    echo " Signup failed"
    exit 1
fi

# ═══ STEP 2: LOGIN ═══
echo -e "\n━━━ STEP 2: LOGIN ━━━"
LOGIN_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"honey badger","password":"ferrari123"}')
echo "$LOGIN_RESP" | python3 -m json.tool 2>/dev/null || echo "$LOGIN_RESP"

if echo "$LOGIN_RESP" | grep -q '"success":true'; then
    echo " Login successful"
else
    echo " Login failed"
    exit 1
fi

# ═══ STEP 3: START BOOKING ═══
echo -e "\n━━━ STEP 3: START BOOKING ━━━"
START_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{
    \"type\":\"START\",
    \"userId\":\"$USER_ID\",
    \"details\":{
      \"userId\":\"$USER_ID\",
      \"destination\":\"Norway\",
      \"travelDate\":\"2026-01-24\"
    }
  }")
echo "$START_RESP"

if echo "$START_RESP" | grep -q "Booking started"; then
    echo " Booking started - Flight, Hotel, Transport booked"
else
    echo " Booking failed"
    exit 1
fi

# Small delay to let activities complete
sleep 2

# ═══ STEP 4: CONFIRM BOOKING ═══
echo -e "\n━━━ STEP 4: CONFIRM BOOKING ━━━"
CONFIRM_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"CONFIRM\",\"userId\":\"$USER_ID\"}")
echo "$CONFIRM_RESP"

if echo "$CONFIRM_RESP" | grep -q "CONFIRM"; then
    echo " Booking confirmed"
else
    echo " Confirmation failed"
    exit 1
fi

sleep 1

# ═══ STEP 5: LOGOUT ═══
echo -e "\n━━━ STEP 5: LOGOUT ━━━"
LOGOUT_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"LOGOUT\",\"userId\":\"$USER_ID\"}")
echo "$LOGOUT_RESP"

if echo "$LOGOUT_RESP" | grep -q "Logged out"; then
    echo " Logout successful"
else
    echo " Logout failed"
fi

echo "Flow Complete"
