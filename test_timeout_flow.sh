#!/bin/bash

BASE_URL="http://localhost:9191/api/travel"


echo "  (no airline selected → auto-cancel)"


echo -e "STEP 1: SIGNUP"
SIGNUP_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{"type":"SIGNUP","userId":"leclerc","password":"ferrari456"}')
echo "$SIGNUP_RESP" | python3 -m json.tool 2>/dev/null || echo "$SIGNUP_RESP"
USER_ID=$(echo "$SIGNUP_RESP" | grep -o '"userId":"[^"]*' | head -1 | cut -d'"' -f4)

if [ -n "$USER_ID" ]; then
    echo " Signup successful - UserID: $USER_ID"
else
    echo "Signup failed"
    exit 1
fi

echo -e "STEP 2: LOGIN"
LOGIN_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"leclerc","password":"ferrari456"}')
echo "$LOGIN_RESP" | python3 -m json.tool 2>/dev/null || echo "$LOGIN_RESP"

if echo "$LOGIN_RESP" | grep -q '"success":true'; then
    echo "Login successful"
else
    echo " Login failed"
    exit 1
fi

echo -e "STEP 3: START BOOKING"
START_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{
    \"type\":\"START\",
    \"userId\":\"$USER_ID\",
    \"details\":{
      \"userId\":\"$USER_ID\",
      \"destination\":\"Japan\",
      \"travelDate\":\"2026-03-10\",
      \"randomId\":\"r2\"
    }
  }")
echo "$START_RESP"

if echo "$START_RESP" | grep -q "Booking started"; then
    echo " Booking started"
    echo ""
    echo "   Intentionally NOT selecting an airline..."
    echo "    Waiting 7 seconds for timeout to trigger..."
else
    echo " Booking failed"
    exit 1
fi

echo -e "STEP 4: WAITING FOR 5s TIMEOUT"
for i in 7 6 5 4 3 2 1; do
    echo "   $i..."
    sleep 1
done

echo ""
echo "Timeout window passed — child workflow should have timed out"
echo "   Check Temporal UI → flight_selection_$USER_ID should show as Completed (timed out)"
echo "   Check Temporal UI → travel_$USER_ID bookingState should be CANCELLED"
echo ""
echo "   Verifying by attempting to confirm (should fail — workflow already ended):"

CONFIRM_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"CONFIRM\",\"userId\":\"$USER_ID\"}")
echo "$CONFIRM_RESP"
echo ""
echo "   (An error above is expected — the workflow already cancelled itself)"


echo "TIMEOUT FLOW COMPLETE"
