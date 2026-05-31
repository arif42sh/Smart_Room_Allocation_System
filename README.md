# Smart Room Allocation System (CR Pilot) 🏫

**Smart Room Allocation System** is a comprehensive Android application designed for efficient classroom management, teacher schedule tracking, and Class Representative (CR) information handling. Built with **MVVM Architecture**, it ensures a scalable and maintainable codebase.

## ✨ Key Features

- **📊 Dynamic Dashboard:** Get a quick overview of system statistics and access core functionalities directly.
- **🚪 Room Management:** View a list of available classrooms with detailed information and booking status.
- **📅 Smart Room Booking:** Seamlessly book classrooms for sessions and track booking history.
- **👨‍🏫 Teacher Directory:** Browse teacher profiles, departments, and their specific class schedules.
- **👥 CR Directory:** Access a centralized list of Class Representatives with their contact details.
- **🔒 Secure Authentication:** Role-based login system for students and CRs.
- **📱 Modern UI:** Clean, responsive interface built with Material Design components.

## 🛠 Tech Stack

- **Language:** Java
- **Architecture:** MVVM (Model-View-ViewModel)
- **Main Database:** MySQL (Remote Database accessed via REST API)
- **Local Cache:** Room Persistence Library (For offline data access)
- **Networking:** Retrofit & GSON
- **UI Components:** ViewBinding, RecyclerView, ConstraintLayout, Material Components
- **Lifecycle Management:** LiveData & ViewModel

## 🏗 Project Structure (MVVM)

- **Model:** Handles the data schema and POJO classes (e.g., `Teacher`, `Room`, `CR`).
- **View:** XML layouts and Activities/Fragments that display the UI.
- **ViewModel:** Manages UI-related data and communication with the Repository (e.g., `RoomViewModel`, `AuthViewModel`).
- **Repository:** Central point for data access, synchronizing between **MySQL API** and local storage.

## 🚀 Installation & Setup

1. **Clone the repository:**
   ```sh
   git clone https://github.com/arif42sh/Smart_Room_Allocation_System.git
   ```

2. **Open in Android Studio:**
   Import the project and wait for Gradle Sync to complete.

3. **Backend Setup:**
   Ensure your **MySQL database** is running and the **PHP API** is reachable.

4. **Build & Run:**
   Run the application on an Emulator or a Physical Android Device.

## 👥 Contributors

- **Arif (Team Leader):** Core Architecture, MVVM Setup, Dashboard, Room & Booking Modules, API/MySQL Integration.
- **Rukaiya:** CR Directory Module, User Profile Module, Splash Screen & Branding.
- **Alif:** Teachers Management Module, Login System, Authentication UI/Logic.

## 📄 License

This project is licensed under the MIT License - see the [LICENSE](LICENSE) file for details.
