#!/bin/bash
# DEFAULT PATH — user does NOT call REQUEST_AIRLINE_SELECTION → direct bookFlight

BASE_URL="http://localhost:9191/api/travel"


echo -e "\n━━━ STEP 1: SIGNUP ━━━"
SIGNUP_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d '{"type":"SIGNUP","userId":"dante","password":"redbull5"}')
echo "$SIGNUP_RESP" | python3 -m json.tool 2>/dev/null || echo "$SIGNUP_RESP"
USER_ID=$(echo "$SIGNUP_RESP" | grep -o '"userId":"[^"]*' | head -1 | cut -d'"' -f4)
[ -n "$USER_ID" ] && echo " Signup - UserID: $USER_ID" || { echo " Signup failed"; exit 1; }

echo -e "\n━━━ STEP 2: LOGIN ━━━"
LOGIN_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"dante","password":"redbull5"}')
echo "$LOGIN_RESP" | python3 -m json.tool 2>/dev/null || echo "$LOGIN_RESP"
echo "$LOGIN_RESP" | grep -q '"success":true' && echo " Login successful" || { echo " Login failed"; exit 1; }

echo -e "\n━━━ STEP 3: START BOOKING ━━━"
START_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d "{\"type\":\"START\",\"userId\":\"$USER_ID\",\"details\":{\"userId\":\"$USER_ID\",\"destination\":\"spain\",\"travelDate\":\"2026-11-25\",\"randomId\":\"r128\",\"userDetails\":\"Dante Alighieri\"}}")
echo "$START_RESP"
echo "$START_RESP" | grep -q "Booking started" && echo " Booking started" || { echo " Start failed"; exit 1; }

echo ""
echo "    NOT calling REQUEST_AIRLINE_SELECTION..."
echo "    Waiting 6 seconds for 5s window to expire (default path kicks in)..."
sleep 6

echo ""
echo "    5s window expired — workflow should have booked flight directly"

echo -e "\n━━━ STEP 4: CONFIRM ━━━"
CONFIRM_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d "{\"type\":\"CONFIRM\",\"userId\":\"$USER_ID\"}")
echo "$CONFIRM_RESP"
echo "$CONFIRM_RESP" | grep -q "CONFIRM" && echo " Confirmed" || echo " Confirm failed"

sleep 1

echo -e "\n━━━ STEP 5: LOGOUT ━━━"
LOGOUT_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d "{\"type\":\"LOGOUT\",\"userId\":\"$USER_ID\"}")
echo "$LOGOUT_RESP"

echo "   DEFAULT PATH COMPLETE"
echo "   Check Temporal UI:"
echo "   - travel_$USER_ID   (parent — took default direct path)"
echo "   - NO flight_selection workflow should exist"
