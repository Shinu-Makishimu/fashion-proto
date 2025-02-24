#!/bin/bash

# Set the API base URL
API_URL="http://localhost:8000"

# Function to make API calls and handle errors
make_request() {
    local step=$1
    local endpoint=$2
    local method=$3
    local data=$4

    echo "Step ${step}"
    response=$(curl -s -w "\n%{http_code}" -X "${method}" \
        "${API_URL}${endpoint}" \
        -H "accept: application/json" \
        -H "Content-Type: application/json" \
        -d "${data}")
    
    status_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed \$d)

    if [ "$status_code" -ge 200 ] && [ "$status_code" -lt 300 ]; then
        echo "Success! Response:"
        echo "$body" | jq '.' 2>/dev/null || echo "$body"
    else
        echo "Error! Status code: $status_code"
        echo "Response:"
        echo "$body" | jq '.' 2>/dev/null || echo "$body"
        exit 1
    fi
    echo -e "\n"
}

# Step 1: Basic Authentication
make_request 1 "/auth/register/step1" "POST" '{
    "email": "test@example.com",
    "password": "securepassword123"
}'

# Step 2: Physical Characteristics
make_request 2 "/auth/register/step2/test@example.com" "POST" '{
    "body_type": "rectangle",
    "eye_color": "blue",
    "hair_color": "blonde",
    "height": 170,
    "weight": 65
}'

# Step 3: Clothing Sizes
make_request 3 "/auth/register/step3/test@example.com" "POST" '{
    "tops_size": "m",
    "bottoms_size": "m",
    "bra_size": "34B"
}'

# Step 4: Style Focus
make_request 4 "/auth/register/step4/test@example.com" "POST" '{
    "work_focus": 8,
    "free_time_focus": 6,
    "evening_focus": 4,
    "budget_preference": 500
}'

# Step 5: Style Exclusions
make_request 5 "/auth/register/step5/test@example.com" "POST" '{
    "excluded_styles": ["crop_tops", "mini_skirts"],
    "excluded_colors": ["neon", "animal_print"]
}'

# Get User Profile
echo "Getting User Profile"
make_request "Final" "/auth/profile/test@example.com" "GET" ""
