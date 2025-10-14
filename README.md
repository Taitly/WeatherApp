# 🌤️ Weather App

[![Java](https://img.shields.io/badge/Java-19-blue.svg)](https://www.java.com/)
[![Gradle](https://img.shields.io/badge/Gradle-8.8-brightgreen.svg)](https://gradle.org/)
[![Spring](https://img.shields.io/badge/Spring-6.2.11-brightgreen.svg)](https://spring.io/projects/spring-framework)
[![Hibernate](https://img.shields.io/badge/Hibernate-7.0.0.Final-orange.svg)](https://hibernate.org/)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-42.7.7-blue.svg)](https://www.postgresql.org/)
[![Flyway](https://img.shields.io/badge/Flyway-11.10.5-blue.svg)](https://flywaydb.org/)
[![Thymeleaf](https://img.shields.io/badge/Thymeleaf-3.1.3.RELEASE-orange.svg)](https://www.thymeleaf.org/)
[![JUnit 5](https://img.shields.io/badge/JUnit%205-5.13.4-brightgreen.svg)](https://junit.org/junit5/)
[![Mockito](https://img.shields.io/badge/Mockito-5.12.0-brightgreen.svg)](https://site.mockito.org/)
[![Build](https://img.shields.io/badge/build-passing-brightgreen.svg)](#)

---

## 📖 About the project

Users can register, log in, and add one or more locations (cities, villages, etc.) to their collection.
The main page displays a list of added locations with the current temperature for each.

---

## ✨ Key features

- 🔐 User registration and authentication
- ➕ Add, view, and delete locations in the personal collection
- 🔍 Search locations by name
- 🌡️ Display current weather for each location using the OpenWeatherMap API
- 🍪 Session management via cookies to maintain user state
- 💻 Clean and responsive UI with Bootstrap 5
- ✅ Integration tests for core services

---

## 🛠 Technologies used

### Language & Build
![Java](https://img.shields.io/badge/Java-ED8B00?style=for-the-badge&logo=java&logoColor=white)
![Gradle](https://img.shields.io/badge/Gradle-02303A?style=for-the-badge&logo=gradle&logoColor=white)

### Backend
![Spring MVC](https://img.shields.io/badge/Spring%20MVC-6DB33F?style=for-the-badge&logo=spring&logoColor=white)
![Hibernate](https://img.shields.io/badge/Hibernate-59666C?style=for-the-badge&logo=hibernate&logoColor=white)
![MapStruct](https://img.shields.io/badge/MapStruct-0B4688?style=for-the-badge)
![BCrypt](https://img.shields.io/badge/BCrypt-0052CC?style=for-the-badge)

### Database
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-336791?style=for-the-badge&logo=postgresql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-315294?style=for-the-badge&logo=flyway&logoColor=white)
![H2](https://img.shields.io/badge/H2-1C6AA4?style=for-the-badge&logo=h2-database&logoColor=white)

### Frontend
![Thymeleaf](https://img.shields.io/badge/Thymeleaf-005F0F?style=for-the-badge&logo=thymeleaf&logoColor=white)
![HTML5](https://img.shields.io/badge/HTML5-E34F26?style=for-the-badge&logo=html5&logoColor=white)
![CSS3](https://img.shields.io/badge/CSS3-1572B6?style=for-the-badge&logo=css3&logoColor=white)
![Bootstrap 5](https://img.shields.io/badge/Bootstrap-6610F2?style=for-the-badge&logo=bootstrap&logoColor=white)

### Testing
![JUnit 5](https://img.shields.io/badge/JUnit_5-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Mockito](https://img.shields.io/badge/Mockito-000000?style=for-the-badge)

### Logging
![Logback](https://img.shields.io/badge/Logback-282C34?style=for-the-badge)
![SLF4J](https://img.shields.io/badge/SLF4J-6B6B6B?style=for-the-badge)

---

## 🗄 Database Architecture

**Users**
- `ID` (int, primary key, auto-increment) — user ID
- `Login` (varchar) — user login, username or email
- `Password` (varchar) — password stored with encryption (e.g., BCrypt)

**Locations**
- `ID` (int, primary key, auto-increment) — location ID
- `Name` (varchar) — location name
- `UserId` (int) — user who added this location
- `Latitude` (decimal) — latitude of the location
- `Longitude` (decimal) — longitude of the location

**Sessions**
- `ID` (UUID, primary key) — session ID
- `UserId` (int) — user for whom the session was created
- `ExpiresAt` (datetime) — session expiration time (creation time plus N hours)

---

## 🌐 Working with OpenWeatherMap API

- Location search by name (uses the geocoding API)  
- Getting weather by coordinates  
- HTTP requests via Java HTTP Client, responses deserialized with Jackson  

---

## 🔑Obtaining your OpenWeatherMap API key

To use the OpenWeatherMap API, you need an API key:

1. Register at [https://openweathermap.org/](https://openweathermap.org/) and create a free account  
2. Generate a free API key, which allows up to 60 requests per minute  
3. Wait for the key activation (which may take a few minutes)  
4. Use this key in your environment variables or JVM options as shown below  

---

## 🚀 Running and setup

1. **Clone the repository**

```
git clone https://github.com/Taitly/WeatherApp.git
cd WeatherApp
```

2. **Database setup**

- Install PostgreSQL  
- Create a database, e.g., `weather_app_db`  
- Create a database user with appropriate privileges  
- Keep connection details (URL, username, password) handy  

3. **Configure environment variables**

The project reads configuration values from environment variables referenced in `application.properties` and `hibernate.properties`:

For  Linux/macOS:

```bash
export API_KEY=your_openweather_api_key
export DB_USERNAME=your_db_username
export DB_PASSWORD=your_db_password
export SPRING_PROFILES_ACTIVE=dev
```

For Windows PowerShell:

```powershell
setx API_KEY "your_openweather_api_key"
setx DB_USERNAME "your_db_username"
setx DB_PASSWORD "your_db_password"
setx SPRING_PROFILES_ACTIVE "dev"
```

> **Note:** Although environment variables are set in your operating system, ensure they are visible to the Tomcat process.
> To do this, define them in Tomcat’s startup scripts (`setenv.sh` or `setenv.bat`), set them as system environment variables if Tomcat runs as a Windows service, or add them as JVM startup options with `-D` flags.
> Restart Tomcat after applying these changes.

4. **Build WAR file**

```
./gradlew war -Dspring.profiles.active=dev
```

5. **Deploy to Tomcat**

- Copy the WAR file from `build/libs/` to your Tomcat `webapps` directory  
- Ensure the environment variables are set in the Tomcat environment (see the note in step 3)  
- Start or restart Tomcat  

6. **Access the application**

Open a web browser and navigate to:

``http://localhost:8080/<context-path>/``

- `<context-path>` corresponds to the WAR name or Tomcat configuration  
- Register and start using the application  

### ⚙️Running and setup with IntelliJ IDEA

For convenient development, you can run the project directly from IntelliJ IDEA:

**Database setup**

1. Open the Database tool window: **View → Tool Windows → Database**  

![Database tool window](docs/images/intellij-database-tool-window.png)

2. Click the + (New) button  

![New datasource button](docs/images/intellij-new-datasource-button.png)

3. Choose **PostgreSQL**  

![Select PostgreSQL](docs/images/intellij-select-postgresql.png)

4. Enter the database name in the **Name** field (e.g., weather_app_db) 

![Enter database name](docs/images/intellij-enter-db-name.png)

5. Enter the username and password for PostgreSQL  

![Enter credentials](docs/images/intellij-enter-credentials.png)

6. Download missing driver files if needed  

![Download driver](docs/images/intellij-download-driver.png)

7. Click **Test Connection**  

![Click test connection](docs/images/intellij-click-test-connection.png)

8. A successful connection message should be displayed  

![Connection success](docs/images/intellij-connection-success.png)

9. Then click **Apply** and **OK**  

![Click apply and OK](docs/images/intellij-click-apply-ok.png)

**Tomcat Server setup**

1. Open the **Run/Debug Configurations** menu in IntelliJ IDEA  

![Run/Debug Configurations](docs/images/intellij-run-debug-configurations.png)

2. Click the **+** button and select **Tomcat Server -> Local**  

![New Tomcat configuration](docs/images/intellij-new-tomcat-config.png)

3. Specify your Tomcat installation directory as the application server  

![Tomcat installation directory](docs/images/intellij-tomcat-install-dir.png)

4. Add a deployment artifact:  

![Deployment artifact setup](docs/images/intellij-deployment-artifact1.png)

   - Select **"WeatherApp:war exploded"** (or create an exploded WAR artifact if it's not present)  

![Deployment artifact setup](docs/images/intellij-deployment-artifact2.png)

   - Remove any preset entry in the **Application context** field to use the root context or specify your desired context path, e.g. `/WeatherApp`  

![Deployment artifact setup](docs/images/intellij-deployment-artifact3.png)

5. In the **VM options** field, add the necessary environment variables as JVM arguments, for example:  

![VM options](docs/images/intellij-vm-options.png)

```
-DAPI_KEY=your_openweather_api_key
-DDB_USERNAME=your_db_username
-DDB_PASSWORD=your_db_password
-Dspring.profiles.active=dev
```

6. Apply and save the configuration  

![Apply and run configuration](docs/images/intellij-apply-run-config.png)

7. Then select and run or debug the Tomcat server directly from IntelliJ IDEA  

![Select Tomcat](docs/images/intellij-select-tomcat.png)
![Run Tomcat](docs/images/intellij-click-run.png)

---

## 🖥 User interface

### Main page

- Location search field  
- List of added locations with current temperature and delete buttons  

![Home page](docs/images/index-page.png)

### Authentication pages

- Login page with authentication form  

![Login page](docs/images/sign-in-page.png)

- Registration page with validation and error handling  

![Registration page](docs/images/sign-up-page.png)

- Redirect from main page to login page if user is not logged in  

### Search results

- Displays search results for location queries
- Allows adding/removing locations from saved list directly on the results page
- Includes a search input for quick new queries without leaving the page

![Search page](docs/images/search-results-page.png)

### Error page

- User-friendly error page with a clear message and a button to return home  

![Error page](docs/images/error-page.png)

---

## 🧪 Testing

- Integration tests for user services, sessions, and OpenWeather API  
- Uses a separate in-memory database for tests  
- Verifies registration logic, session creation, API error handling, and session expiration  

---

## 📚 Source of the specification

This project is implemented according to the technical specification from the learning roadmap:
[https://zhukovsd.github.io/java-backend-learning-course/projects/weather-viewer/](https://zhukovsd.github.io/java-backend-learning-course/projects/weather-viewer/)