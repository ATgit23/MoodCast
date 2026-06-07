# 🎵 MoodCast

> Tell us how you feel. We'll find the perfect soundtrack.

MoodCast is a full-stack emotion-based web application that performs
real-time sentiment analysis on user input and recommends music and
quotes matched to their detected mood.

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | HTML5, CSS3, JavaScript (ES6) |
| Backend | Java, Servlet API (javax), Apache Tomcat 9 |
| Database | MySQL 8 |
| Build | Apache Maven |
| NLP | Custom lexicon-based sentiment engine |

## Features
- Sentiment analysis with negation and intensifier handling
- 5 mood categories: Very Positive, Positive, Neutral, Negative, Very Negative
- Music recommendations from MySQL based on detected mood
- Inspirational quotes matched to emotional state
- Animated dark UI with mood-based color themes
- Client-side fallback when backend is unreachable

## Project Structure
MoodCast/
├── src/main/
│   ├── java/com/moodcast/
│   │   ├── util/DBConnection.java
│   │   ├── service/SentimentService.java
│   │   └── servlet/MoodServlet.java
│   └── webapp/
│       ├── index.html
│       ├── result.html
│       ├── css/style.css
│       ├── js/app.js
│       └── WEB-INF/web.xml
└── pom.xml

## Setup & Run

### Prerequisites
- JDK 17+
- Apache Tomcat 9
- MySQL 8
- Maven

### Database Setup
```sql
CREATE DATABASE moodcast_db;
USE moodcast_db;
-- Run the SQL from /docs/schema.sql
```

### Configure DB credentials
Edit `src/main/java/com/moodcast/util/DBConnection.java`:
```java
private static final String PASSWORD = "your_password";
```

### Build
```bash
mvn clean package
```

### Deploy
Copy `target/moodcast.war` to Tomcat's `webapps/` folder and start Tomcat.

### Access
http://localhost:8080/moodcast

## API
POST /api/analyze
Content-Type: multipart/form-data
Param: text (string)
Response: {
"mood":    "positive",
"emoji":   "😊",
"message": "...",
"quotes":  [ { "text": "...", "author": "..." } ],
"music":   [ { "title": "...", "artist": "...", "genre": "..." } ]
}
## Screenshots
![img.png](img.png)

## License
MIT
