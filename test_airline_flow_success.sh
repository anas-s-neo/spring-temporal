#!/bin/bash

BASE_URL="http://localhost:9191/api/travel"



echo -e " STEP 1: SIGNUP"
SIGNUP_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{"type":"SIGNUP","userId":"bowser","password":"ferrari123"}')
echo "$SIGNUP_RESP" | python3 -m json.tool 2>/dev/null || echo "$SIGNUP_RESP"
USER_ID=$(echo "$SIGNUP_RESP" | grep -o '"userId":"[^"]*' | head -1 | cut -d'"' -f4)

if [ -n "$USER_ID" ]; then
    echo "Signup successful - UserID: $USER_ID"
else
    echo " Signup failed"
    exit 1
fi

# ═══ STEP 2: LOGIN ═══
echo -e "STEP 2: LOGIN"
LOGIN_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"bowser","password":"ferrari123"}')
echo "$LOGIN_RESP" | python3 -m json.tool 2>/dev/null || echo "$LOGIN_RESP"

if echo "$LOGIN_RESP" | grep -q '"success":true'; then
    echo " Login successful"
else
    echo " Login failed"
    exit 1
fi

# ═══ STEP 3: START BOOKING ═══
echo -e "STEP 3: START BOOKING"
START_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{
    \"type\":\"START\",
    \"userId\":\"$USER_ID\",
    \"details\":{
      \"userId\":\"$USER_ID\",
      \"destination\":\"rome\",
      \"travelDate\":\"2026-11-4\",
      \"randomId\":\"r3\"
    }
  }")
echo "$START_RESP"

if echo "$START_RESP" | grep -q "Booking started"; then
    echo " Booking started"
    echo ""
    echo "   Available airlines:"
    echo "   1. IndiGo"
    echo "   2. Air India"
    echo "   3. SpiceJet"
    echo ""
    echo "    You have 5 seconds to select an airline..."
else
    echo " Booking failed"
    exit 1
fi

echo -e " STEP 4: SELECT AIRLINE"

sleep 2

AIRLINE="Air India"
echo "   Selecting airline: $AIRLINE"

AIRLINE_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"SELECT_AIRLINE\",\"userId\":\"$USER_ID\",\"password\":\"$AIRLINE\"}")
echo "$AIRLINE_RESP"

if echo "$AIRLINE_RESP" | grep -q "submitted"; then
    echo " Airline '$AIRLINE' selected successfully"
else
    echo " Airline selection failed"
    exit 1
fi

sleep 2

echo -e " STEP 5: CONFIRM BOOKING"
CONFIRM_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"CONFIRM\",\"userId\":\"$USER_ID\"}")
echo "$CONFIRM_RESP"

if echo "$CONFIRM_RESP" | grep -q "CONFIRM"; then
    echo "Booking confirmed"
else
    echo " Confirmation failed"
    exit 1
fi

sleep 1

echo -e " STEP 6: LOGOUT"
LOGOUT_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"LOGOUT\",\"userId\":\"$USER_ID\"}")
echo "$LOGOUT_RESP"

if echo "$LOGOUT_RESP" | grep -q "Logged out"; then
    echo " Logout successful"
else
    echo " Logout failed"
fi

echo "   FLOW COMPLETE"
