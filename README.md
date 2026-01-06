Code Profile Analyzer — Competitive Coding Insights Dashboard

Code Profile Analyzer is a backend-driven analytics application that fetches a user’s LeetCode profile statistics, processes the data, and stores the results in a MySQL database. Recruiters and students can use it to assess coding performance based on problem-solving activity and difficulty-level distribution.

🚀 Features

✔ Fetch LeetCode profile data via API / scraping
✔ Store user statistics in MySQL
✔ REST API to fetch & view saved profiles
✔ Service–Repository layered architecture
✔ JSON parsing using Jackson
✔ Supports future GitHub integration & dashboards

🛠️ Tech Stack

Java 17

Spring Boot (REST API)

Spring Data JPA

MySQL

Jackson ObjectMapper

Postman (API Testing)

📁 Project Structure
CodeProfileAnalyzer
 ├── Controller
 ├── Service
 ├── Repository
 ├── Model
 └── resources

🔗 API Endpoints
🟣 Fetch & Save Profile (Scrape → DB)
POST /api/leetcode/fetch/{username}

🟢 View Profile From Database
GET /api/leetcode/{username}

🧩 Sample Response
{
  "username": "karthikn_balakrishnan",
  "easySolved": 120,
  "mediumSolved": 85,
  "hardSolved": 12,
  "totalSolved": 217
}

⚙️ Setup & Run
1️⃣ Clone the repo
git clone https://github.com/your-username/code-profile-analyzer.git

2️⃣ Configure MySQL (create DB)
CREATE DATABASE leetcode;

3️⃣ Update application.properties
spring.datasource.url=jdbc:mysql://localhost:3306/leetcode
spring.datasource.username=your_user
spring.datasource.password=your_pass
spring.jpa.hibernate.ddl-auto=update
spring.jpa.properties.hibernate.dialect=org.hibernate.dialect.MySQLDialect

4️⃣ Run the application
mvn spring-boot:run


🤝 Contributions

Pull requests are welcome. For major changes, please open an issue first to discuss what you’d like to improve.

🙌 Acknowledgements

Inspired by competitive programming platforms and developer profiling tools.

🧑‍💻 Author

Karthikeyan Balakrishnan
Backend Developer — Java | Spring Boot
