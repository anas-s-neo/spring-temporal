#!/bin/bash

BASE_URL="http://localhost:9191/api/travel"


echo "flow has started"

# ═══ STEP 1: SIGNUP ═══
echo "━━━ STEP 1: SIGNUP ━━━"
SIGNUP_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{"type":"SIGNUP","userId":"bottas","password":"mercedes123"}')
echo "$SIGNUP_RESP" | python3 -m json.tool 2>/dev/null || echo "$SIGNUP_RESP"
USER_ID=$(echo "$SIGNUP_RESP" | grep -o '"userId":"[^"]*' | head -1 | cut -d'"' -f4)
echo "UserID: $USER_ID"

# ═══ STEP 2: LOGIN ═══
echo -e "\n━━━ STEP 2: LOGIN ━━━"
curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"bottas","password":"mercedes123"}' | python3 -m json.tool 2>/dev/null
echo "Logged in"

# ═══ STEP 3: START BOOKING ═══
echo -e "\n━━━ STEP 3: START BOOKING ━━━"
curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{
    \"type\":\"START\",
    \"userId\":\"$USER_ID\",
    \"details\":{
      \"userId\":\"$USER_ID\",
      \"destination\":\"netherland\",
      \"travelDate\":\"2026-07-05\"
    }
  }"
echo ""
echo "Booking started - Flight booked"

# Wait for flight booking to complete
sleep 2

# ═══ STEP 4: LOGOUT (User leaves mid-flow) ═══
echo -e "\n━━━ STEP 4: LOGOUT (User leaves mid-flow) ━━━"
curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"LOGOUT\",\"userId\":\"$USER_ID\"}"
echo ""
echo "User logged out - Booking INCOMPLETE"

sleep 2

# ═══ STEP 5: LOGIN AGAIN (User returns) ═══
echo -e "\n━━━ STEP 5: LOGIN AGAIN (User returns) ━━━"
curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"bottas","password":"mercedes123"}' | python3 -m json.tool 2>/dev/null
echo " User logged back in"

# ═══ STEP 6: RESUME BOOKING ═══
echo -e "\n━━━ STEP 6: RESUME BOOKING ━━━"
RESUME_RESP=$(curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"RESUME\",\"userId\":\"$USER_ID\"}")
echo "$RESUME_RESP"
echo " Booking resumed from where user left off"

sleep 2

# ═══ STEP 7: CONFIRM BOOKING ═══
echo -e "\n━━━ STEP 7: CONFIRM BOOKING ━━━"
curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"CONFIRM\",\"userId\":\"$USER_ID\"}"
echo ""
echo " Booking confirmed!"

sleep 1

# ═══ STEP 8: FINAL LOGOUT ═══
echo -e "\n━━━ STEP 8: FINAL LOGOUT ━━━"
curl -s -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"LOGOUT\",\"userId\":\"$USER_ID\"}"
echo ""
echo " Final logout - Session ended"

echo "flow completed"
