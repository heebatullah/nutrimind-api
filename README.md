#  NutriMind API
> **AI-Powered Nutrition Intelligence REST API**
> Built with Java + Spring Boot + Google Gemini 2.0

---

## 1. Title & Objective

**Technology Chosen:** Spring Boot + Google Gemini 2.0 Flash AI

**Why I chose it:**
- Understand how APIs are built from scratch, not just consumed
- Spring Boot is widely used in industry (banking, e-commerce, enterprise systems)
- Gemini AI integration makes the project creative and unique
- Beginner-friendly framework with real-world relevance

**End Goal:**
Build a fully functional REST API with 5 endpoints including one AI-powered
endpoint (`POST /foods/analyze`) that sends food data to Google Gemini and
returns a structured NutriReport with health insights, suggestions, and a health score.

---

## 2. Quick Summary of the Technology

**Spring Boot** is an open-source Java framework that simplifies building
production-grade backend applications and RESTful APIs. It comes with
pre-configured defaults so developers can focus on writing business logic
rather than boilerplate setup.

**Where it is used:**
- Banking systems (microservices for transactions and authentication)
- E-commerce platforms (product, order, and inventory APIs)
- Enterprise SaaS products (CRM, ERP backend services)
- Healthcare data APIs

**Real-world example:** Netflix uses Spring Boot for several of its backend
microservices, handling millions of API requests daily.

---

## 3. System Requirements

| Requirement         | Version / Details                          |
|---------------------|--------------------------------------------|
| Operating System    | Windows 10/11, macOS 12+, or Linux         |
| Java JDK            | Java 17 (LTS) or higher                    |
| Maven               | 3.8+ (bundled with most Java installs)     |
| VS Code             | Latest stable version                      |
| VS Code Extension   | Extension Pack for Java (Microsoft)        |
| Postman             | Any recent version (for API testing)       |
| Gemini API Key      | Free — from Google AI Studio               |

---

## 4. Installation & Setup Instructions

### Step 1 — Install Java 17
Download from [adoptium.net](https://adoptium.net/) then verify:
```bash
java -version
# Expected: openjdk version "17.x.x"
```

### Step 2 — Install VS Code + Java Extension Pack
- Download VS Code from [code.visualstudio.com](https://code.visualstudio.com/)
- Open VS Code → Extensions (`Ctrl+Shift+X`) → search **Extension Pack for Java** → Install

### Step 3 — Get a FREE Gemini API Key
- Go to [https://aistudio.google.com/app/apikey](https://aistudio.google.com/app/apikey)
- Sign in with a Google account
- Click **Create API Key** → copy it

### Step 4 — Open the Project
```bash
# Unzip the project then open it in VS Code
code nutrimind-api
```

### Step 5 — Add Your API Key
Open `src/main/resources/application.properties` and replace:
```properties
# Before:
gemini.api.key=YOUR_GEMINI_API_KEY_HERE

# After:
gemini.api.key=AIzaSyABC123...
```

### Step 6 — Run the API
```bash
mvn clean spring-boot:run
```

You should see:
```
╔══════════════════════════════════════════════════╗
║        🥗 NutriMind API is Running!              ║
║   Visit: http://localhost:8080/foods             ║
║   AI Analyze: POST /foods/analyze                ║
╚══════════════════════════════════════════════════╝
```

---

## 5. Minimal Working Example

### GET all foods
```http
GET http://localhost:8080/foods
```
**Expected response:**
```json
[
  {
    "id": 1,
    "name": "Brown Rice",
    "category": "Carbs",
    "caloriesPer100g": 216,
    "proteinGrams": 5.0,
    "carbsGrams": 45.0,
    "fatGrams": 1.8,
    "notes": "Slow-release carb, great for sustained energy"
  }
]
```

### POST a new food
```http
POST http://localhost:8080/foods
Content-Type: application/json

{
  "name": "Oats",
  "category": "Carbs",
  "caloriesPer100g": 389,
  "proteinGrams": 17.0,
  "carbsGrams": 66.0,
  "fatGrams": 7.0,
  "notes": "Great breakfast option, high in fibre"
}
```

### POST /foods/analyze — ⭐ AI Meal Analysis
```http
POST http://localhost:8080/foods/analyze
Content-Type: application/json

{
  "foodIds": [1, 2, 3]
}
```
**Expected NutriReport response:**
```json
{
  "meal": "Brown Rice, Grilled Chicken Breast, Spinach",
  "totalCalories": 404,
  "totalProtein": 38.9,
  "totalCarbs": 48.6,
  "totalFat": 5.8,
  "aiInsight": "This meal is nutritionally well-balanced with a strong protein content...",
  "suggestion": "Add avocado for healthy monounsaturated fats to improve satiety.",
  "healthScore": "8/10 - Excellent protein and micronutrient balance"
}
```

---

## 6. AI Prompt Journal

### Prompt 1 — Project Structure
**Prompt used:**
> "Generate a Spring Boot 3.2 project structure for a REST API called NutriMind.
> Include model, repository, service, and controller layers. Use Lombok and OkHttp."

**AI response summary:**
The AI generated the full Maven `pom.xml` with correct dependencies and explained
the layered architecture pattern — why each layer exists and how Spring manages
beans via dependency injection.

**Evaluation:** Extremely helpful. Saved ~30 minutes of boilerplate setup. The
explanation of `@Service` vs `@Repository` vs `@RestController` was very clear.

---

### Prompt 2 — Gemini API Integration
**Prompt used:**
> "Show me how to call Google Gemini 2.0 Flash REST API from Java using OkHttp.
> Parse the JSON response and extract the text from candidates[0].content.parts[0].text"

**AI response summary:**
The AI showed the exact JSON structure Gemini expects and how to navigate the
nested response. It also showed how to inject the API key securely via
`application.properties` rather than hardcoding it.

**Evaluation:** Very helpful. The JSON path for extracting the AI response was
something I would have had to figure out by trial and error.

---

### Prompt 3 — Structured AI Prompt Design
**Prompt used:**
> "Write a nutrition analysis prompt for Gemini that takes meal name, calories,
> protein, carbs, and fat as input, and returns INSIGHT:, SUGGESTION:, and SCORE:
> fields that are easy to parse in Java."

**AI response summary:**
The AI designed a structured prompt template using labelled output fields, making
Java string parsing straightforward without needing to decode JSON from the AI.

**Evaluation:** This was a key insight — labelled text fields eliminated a whole
layer of potential JSON parsing errors from the AI response.

---

### Prompt 4 — Fixing the Integer/Long Cast Error
**Prompt used:**
> "In Spring Boot, when I use Map<String, List<Long>> as a @RequestBody,
> Jackson throws: class java.lang.Integer cannot be cast to class java.lang.Long.
> How do I fix this?"

**AI response summary:**
The AI explained that Jackson deserializes JSON numbers as `Integer` by default
when the generic type is erased at runtime. The fix was replacing the raw Map
with a typed inner class so Jackson reads the field type directly.

**Evaluation:** Saved significant debugging time. The explanation of Java type
erasure was educational and helped me understand why the error happened.

---

## 7. Common Issues & Fixes

### ❌ `java` is not recognized
**Cause:** Java not installed or not on your PATH.
**Fix:** Download Java 17 from [adoptium.net](https://adoptium.net/). On Windows,
check "Add to PATH" during installation. Then restart VS Code and run `java -version`.

---

### ❌ Gemini API 404 — model not found
**Cause:** Model name in the URL is outdated (Gemini 1.5 is retired).
**Fix:** In `GeminiService.java`, make sure the URL uses `gemini-2.0-flash`:
```java
"https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent"
```
Then run `mvn clean spring-boot:run` to force a full recompile.

---

### ❌ 403 Forbidden from Gemini API
**Cause:** API key is invalid or not yet active.
**Fix:** Go to [aistudio.google.com/app/apikey](https://aistudio.google.com/app/apikey),
generate a new key, paste it into `application.properties`. Wait 1-2 minutes before testing.

---

### ❌ Content-Type not supported (415 error)
**Cause:** Postman is sending `text/plain` instead of `application/json`.
**Fix:** In Postman → Body → select **raw** → select **JSON** from the dropdown.
Also add header: `Content-Type = application/json`.

---

### ❌ Port 8080 already in use
**Cause:** Another process is using port 8080.
**Fix:** Change the port in `application.properties`:
```properties
server.port=8081
```

---

### ❌ `class Integer cannot be cast to Long`
**Cause:** Jackson deserializes JSON numbers as `Integer` when generic types
are erased at runtime.
**Fix:** Use a typed inner class for the request body instead of `Map<String, List<Long>>`.

---

## 8. References

### Official Documentation
- Spring Boot: [docs.spring.io/spring-boot](https://docs.spring.io/spring-boot/docs/current/reference/html/)
- Google Gemini API: [ai.google.dev/gemini-api/docs](https://ai.google.dev/gemini-api/docs)
- Lombok: [projectlombok.org](https://projectlombok.org/features/)
- OkHttp: [square.github.io/okhttp](https://square.github.io/okhttp/)

### Tutorials & Videos
- Spring Boot in 100 Seconds — Fireship (YouTube)
- Building a REST API with Spring Boot — Amigoscode (YouTube)
- Google Gemini API Quickstart — Google Developers (YouTube)

### Tools Used
- Postman — API testing: [postman.com](https://www.postman.com/)
- Spring Initializr — Project scaffolding: [start.spring.io](https://start.spring.io/)
- Google AI Studio — API key: [aistudio.google.com](https://aistudio.google.com/)
- Adoptium — Java 17: [adoptium.net](https://adoptium.net/)

---

## 📁 Project Structure
```
nutrimind-api/
├── pom.xml                                         # Maven dependencies
├── README.md                                       # This file
└── src/main/
    ├── java/com/nutrimind/
    │   ├── NutriMindApplication.java               # App entry point
    │   ├── model/
    │   │   ├── Food.java                           # Data model
    │   │   └── NutriReport.java                    # AI response model
    │   ├── repository/
    │   │   └── FoodRepository.java                 # In-memory data store
    │   ├── service/
    │   │   ├── FoodService.java                    # Business logic
    │   │   └── GeminiService.java                  # Gemini AI integration
    │   └── controller/
    │       └── FoodController.java                 # REST endpoints
    └── resources/
        └── application.properties                  # Config + API key
```

---

*NutriMind API - Capstone Project 2026*