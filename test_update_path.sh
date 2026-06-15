#!/bin/bash
# UPDATE PATH — user calls REQUEST_AIRLINE_SELECTION → subflow triggers

BASE_URL="http://localhost:9191/api/travel"


echo -e "\n━━━ STEP 1: SIGNUP ━━━"
SIGNUP_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d '{"type":"SIGNUP","userId":"isack","password":"mercedes44"}')
echo "$SIGNUP_RESP" | python3 -m json.tool 2>/dev/null || echo "$SIGNUP_RESP"
USER_ID=$(echo "$SIGNUP_RESP" | grep -o '"userId":"[^"]*' | head -1 | cut -d'"' -f4)
[ -n "$USER_ID" ] && echo " Signup - UserID: $USER_ID" || { echo " Signup failed"; exit 1; }

# STEP 2: LOGIN
echo -e "\n━━━ STEP 2: LOGIN ━━━"
LOGIN_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"isack","password":"mercedes44"}')
echo "$LOGIN_RESP" | python3 -m json.tool 2>/dev/null || echo "$LOGIN_RESP"
echo "$LOGIN_RESP" | grep -q '"success":true' && echo " Login successful" || { echo " Login failed"; exit 1; }

echo -e "\n━━━ STEP 3: START BOOKING ━━━"
START_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d "{\"type\":\"START\",\"userId\":\"$USER_ID\",\"details\":{\"userId\":\"$USER_ID\",\"destination\":\"miami\",\"travelDate\":\"2026-5-12\",\"randomId\":\"r134\",\"userDetails\":\"Sir Isaac Newton\"}}")
echo "$START_RESP"
echo "$START_RESP" | grep -q "Booking started" && echo " Booking started" || { echo "Start failed"; exit 1; }

echo ""
echo "    Workflow is running. Calling UPDATE within 5s window..."
sleep 1

echo -e "\n━━━ STEP 4: REQUEST AIRLINE SELECTION (UpdateMethod) ━━━"
UPDATE_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d "{\"type\":\"REQUEST_AIRLINE_SELECTION\",\"userId\":\"$USER_ID\"}")
echo "$UPDATE_RESP"
echo "$UPDATE_RESP" | grep -q "triggered" && echo " Update accepted — subflow triggered" || echo "Check response above"

echo ""
echo "    Airline subflow is now running (5s window)..."
sleep 1

echo -e "\n━━━ STEP 5: SELECT AIRLINE ━━━"
AIRLINE_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d "{\"type\":\"SELECT_AIRLINE\",\"userId\":\"$USER_ID\",\"password\":\"Air India\"}")
echo "$AIRLINE_RESP"
echo "$AIRLINE_RESP" | grep -q "submitted" && echo "Airline selected: Air India" || echo "  Check response"

sleep 3

echo -e "\n━━━ STEP 6: CONFIRM ━━━"
CONFIRM_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d "{\"type\":\"CONFIRM\",\"userId\":\"$USER_ID\"}")
echo "$CONFIRM_RESP"
echo "$CONFIRM_RESP" | grep -q "CONFIRM" && echo " Confirmed" || echo " Confirm failed"

sleep 1

echo -e "\n━━━ STEP 7: LOGOUT ━━━"
LOGOUT_RESP=$(curl -s -X POST $BASE_URL -H "Content-Type: application/json" \
  -d "{\"type\":\"LOGOUT\",\"userId\":\"$USER_ID\"}")
echo "$LOGOUT_RESP"

echo "   UPDATE PATH COMPLETE"
echo "   Check Temporal UI:"
echo "   - travel_$USER_ID
echo "   - flight_selection_$USER_ID
