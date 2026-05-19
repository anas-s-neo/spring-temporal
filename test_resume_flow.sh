#!/bin/bash

BASE_URL="http://localhost:9191/travel"


echo ""

# Step 1: SIGNUP
echo "=== STEP 1: SIGNUP  ==="
SIGNUP_RESP=$(curl -s -X POST $BASE_URL/signup \
  -H "Content-Type: application/json" \
  -d '{"type":"SIGNUP","userId":"gliam lawson","password":"password123"}')
echo "$SIGNUP_RESP"
USER_ID=$(echo "$SIGNUP_RESP" | grep -o '"userId":"[^"]*' | head -1 | cut -d'"' -f4)
echo " User ID: $USER_ID"

# Step 2: LOGIN

echo -e "\n=== STEP 2: LOGIN ==="
LOGIN_RESP=$(curl -s -X POST $BASE_URL/login \
  -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"liam lawson","password":"password123"}')
echo "$LOGIN_RESP"
echo " Session created"

# Step 3: START BOOKING

echo -e "\n=== STEP 3: START BOOKING ==="
START_RESP=$(curl -s -X POST $BASE_URL/execute \
  -H "Content-Type: application/json" \
  -d "{
    \"type\":\"START\",
    \"userId\":\"$USER_ID\",
    \"details\":{
      \"userId\":\"$USER_ID\",
      \"destination\":\"Silverstone\",
      \"travelDate\":\"2026-07-05\"
    }
  }")
echo "$START_RESP"
echo " Booking workflow started"

# Small delay to let workflow progress
sleep 3


# Step 4: LOGOUT
echo -e "\n=== STEP 4: LOGOUT (User leaves before confirming) ==="
LOGOUT_RESP=$(curl -s -X POST $BASE_URL/logout \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"LOGOUT\",\"userId\":\"$USER_ID\"}")
echo "$LOGOUT_RESP"
echo " User logged out - Booking incomplete!"

sleep 2

# Step 5: LOGIN AGAIN

echo -e "\n=== STEP 5: LOGIN AGAIN (User returns) ==="
LOGIN_RESP2=$(curl -s -X POST $BASE_URL/login \
  -H "Content-Type: application/json" \
  -d '{"type":"LOGIN","userId":"liam lawson","password":"password123"}')
echo "$LOGIN_RESP2"
echo " Session re-created"

# Step 6: RESUME BOOKING (Continue from where left off)
echo -e "\n=== STEP 6: RESUME BOOKING ==="
RESUME_RESP=$(curl -s -X POST $BASE_URL/resume/$USER_ID)
echo "$RESUME_RESP"
echo " Booking resumed!"

sleep 2

# Step 7: CONFIRM (Complete the booking)

echo -e "\n=== STEP 7: CONFIRM BOOKING ==="
CONFIRM_RESP=$(curl -s -X POST $BASE_URL/execute \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"CONFIRM\",\"userId\":\"$USER_ID\"}")
echo "$CONFIRM_RESP"
echo " Booking confirmed!"

sleep 2

# Step 8: LOGOUT

echo -e "\n=== STEP 8: FINAL LOGOUT ==="
FINAL_LOGOUT=$(curl -s -X POST $BASE_URL/logout \
  -H "Content-Type: application/json" \
  -d "{\"type\":\"LOGOUT\",\"userId\":\"$USER_ID\"}")
echo "$FINAL_LOGOUT"
echo " Session ended"


# Summary

echo " Resume flow test finished!"