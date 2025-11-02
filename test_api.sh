#!/bin/bash

BASE_URL="http://localhost:8080/api/tasks"

echo "=========================================="
echo "Task Manager API Test Script"
echo "=========================================="
echo ""

echo "1. Creating a task as John (User ID: 2)..."
curl -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{
    "title": "Fix bug in login feature",
    "description": "Resolve the authentication issue reported by QA",
    "status": "TODO"
  }' 2>/dev/null | python3 -m json.tool
echo ""
echo ""

echo "2. Creating a task as Jane (User ID: 3)..."
curl -X POST $BASE_URL \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 3" \
  -d '{
    "title": "Prepare presentation",
    "description": "Create slides for weekly team meeting",
    "status": "IN_PROGRESS"
  }' 2>/dev/null | python3 -m json.tool
echo ""
echo ""

echo "3. John (regular user) gets his tasks (should see only his own)..."
curl -X GET $BASE_URL -H "X-User-Id: 2" 2>/dev/null | python3 -m json.tool
echo ""
echo ""

echo "4. Admin (User ID: 1) gets all tasks (should see all)..."
curl -X GET $BASE_URL -H "X-User-Id: 1" 2>/dev/null | python3 -m json.tool
echo ""
echo ""

echo "5. Admin filters tasks by status=TODO..."
curl -X GET "${BASE_URL}?status=TODO" -H "X-User-Id: 1" 2>/dev/null | python3 -m json.tool
echo ""
echo ""

echo "6. John updates his task (ID: 1)..."
curl -X PUT ${BASE_URL}/1 \
  -H "Content-Type: application/json" \
  -H "X-User-Id: 2" \
  -d '{
    "status": "IN_PROGRESS",
    "description": "Working on the fix - testing authentication flow"
  }' 2>/dev/null | python3 -m json.tool
echo ""
echo ""

echo "7. John tries to access Jane's task (ID: 2) - should be FORBIDDEN..."
curl -X GET ${BASE_URL}/2 -H "X-User-Id: 2" 2>/dev/null | python3 -m json.tool
echo ""
echo ""

echo "8. Admin accesses Jane's task (ID: 2) - should work..."
curl -X GET ${BASE_URL}/2 -H "X-User-Id: 1" 2>/dev/null | python3 -m json.tool
echo ""
echo ""

echo "9. John tries to delete Jane's task (ID: 2) - should be FORBIDDEN..."
HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE ${BASE_URL}/2 -H "X-User-Id: 2")
echo "HTTP Status: $HTTP_STATUS"
if [ "$HTTP_STATUS" = "403" ]; then
    echo "✓ Permission denied as expected"
else
    echo "✗ Expected 403 but got $HTTP_STATUS"
fi
echo ""
echo ""

echo "10. John deletes his own task (ID: 1) - should work..."
HTTP_STATUS=$(curl -s -o /dev/null -w "%{http_code}" -X DELETE ${BASE_URL}/1 -H "X-User-Id: 2")
echo "HTTP Status: $HTTP_STATUS"
if [ "$HTTP_STATUS" = "204" ]; then
    echo "✓ Task deleted successfully"
else
    echo "✗ Expected 204 but got $HTTP_STATUS"
fi
echo ""
echo ""

echo "11. Verify task was deleted - getting all tasks..."
curl -X GET $BASE_URL -H "X-User-Id: 1" 2>/dev/null | python3 -m json.tool
echo ""
echo ""

echo "=========================================="
echo "Test completed!"
echo "=========================================="

