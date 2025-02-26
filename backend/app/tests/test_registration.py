import requests
import json

BASE_URL = "http://localhost:8000"

def test_successful_registration():
    print("\nTesting successful registration flow...")
    
    # Step 1: Create account
    step1_data = {
        "email": "test@example.com",
        "password": "testpassword123"
    }
    response = requests.post(f"{BASE_URL}/auth/register/step1", json=step1_data)
    print(f"Step 1 response: {response.status_code} - {response.json()}")
    assert response.status_code == 201

    # Step 2: Physical characteristics
    step2_data = {
        "bodyType": "RECTANGLE",
        "eyeColor": "BLUE",
        "hairColor": "BLONDE",
        "height": 170.5,
        "weight": 65.0
    }
    response = requests.post(f"{BASE_URL}/auth/register/step2/test@example.com", json=step2_data)
    print(f"Step 2 response: {response.status_code} - {response.json()}")
    assert response.status_code == 200

    # Step 3: Clothing sizes
    step3_data = {
        "topsSize": "M",
        "bottomsSize": "M",
        "braSize": ""
    }
    response = requests.post(f"{BASE_URL}/auth/register/step3/test@example.com", json=step3_data)
    print(f"Step 3 response: {response.status_code} - {response.json()}")
    assert response.status_code == 200

    # Step 4: Style preferences
    step4_data = {
        "workFocus": 3,
        "freeTimeFocus": 4,
        "eveningFocus": 2,
        "budgetPreference": 3
    }
    response = requests.post(f"{BASE_URL}/auth/register/step4/test@example.com", json=step4_data)
    print(f"Step 4 response: {response.status_code} - {response.json()}")
    assert response.status_code == 200

    # Step 5: Style exclusions
    step5_data = {
        "excludedStyles": ["formal", "bohemian"],
        "excludedColors": ["yellow", "orange"]
    }
    response = requests.post(f"{BASE_URL}/auth/register/step5/test@example.com", json=step5_data)
    print(f"Step 5 response: {response.status_code} - {response.json()}")
    assert response.status_code == 200

    # Verify profile exists
    response = requests.get(f"{BASE_URL}/auth/profile/test@example.com")
    print(f"Profile verification response: {response.status_code} - {response.json()}")
    assert response.status_code == 200

def test_error_cases():
    print("\nTesting error cases...")
    
    # Test trying to start from step 2 without step 1
    step2_data = {
        "bodyType": "RECTANGLE",
        "eyeColor": "BLUE",
        "hairColor": "BLONDE",
        "height": 170.5,
        "weight": 65.0
    }
    response = requests.post(f"{BASE_URL}/auth/register/step2/nonexistent@example.com", json=step2_data)
    print(f"Step 2 without step 1 response: {response.status_code} - {response.json()}")
    assert response.status_code == 404

    # Test duplicate registration
    step1_data = {
        "email": "test@example.com",
        "password": "testpassword123"
    }
    response = requests.post(f"{BASE_URL}/auth/register/step1", json=step1_data)
    print(f"Duplicate registration response: {response.status_code} - {response.json()}")
    assert response.status_code == 400

if __name__ == "__main__":
    try:
        test_successful_registration()
        print("\n✅ Successful registration test passed!")
        
        test_error_cases()
        print("\n✅ Error cases test passed!")
        
    except AssertionError as e:
        print(f"\n❌ Test failed: {str(e)}")
    except Exception as e:
        print(f"\n❌ Test failed with error: {str(e)}")
