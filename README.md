# Campus Facility Maintenance Request and Tracking System

An Android-based system for reporting, managing, and tracking campus facility maintenance requests.

## 1. Project Overview

The **Campus Facility Maintenance Request and Tracking System** is an Android application designed to improve how maintenance problems are reported, managed, assigned, and resolved within a university campus.

In a university environment, students and other campus users may experience problems such as damaged classroom furniture, electrical failures, water supply issues, plumbing problems, and other facility-related concerns.

When maintenance problems are reported through informal communication methods, it can be difficult to track requests, monitor their progress, assign responsible staff, and ensure timely resolution.

This project aims to provide a centralized digital platform where students can submit maintenance requests, administrators can manage and assign them, and maintenance staff can handle assigned tasks and update their progress.

## 2. Problem Statement

Traditional maintenance reporting processes may involve verbal communication or other informal methods. These approaches can create several challenges:

- Maintenance requests may be forgotten or overlooked.
- Students may not know the progress of their reported problems.
- Administrators may struggle to organize and prioritize requests.
- Maintenance staff may not receive clearly assigned tasks.
- Tracking completed and unresolved maintenance activities can be difficult.

The proposed system addresses these challenges by providing a centralized and organized maintenance management process.

## 3. Project Objectives

### General Objective

To develop an Android-based facility maintenance request and tracking system that improves the reporting, management, assignment, and resolution of campus maintenance problems.

### Specific Objectives

- Provide students with a convenient way to report facility problems.
- Allow students to monitor the status of their maintenance requests.
- Enable administrators to manage users and maintenance requests.
- Support assigning maintenance tasks to responsible staff.
- Allow maintenance staff to update task progress.
- Maintain maintenance request history and status records.
- Improve communication and accountability throughout the maintenance process.

## 4. Intended Users and System Roles

The application has three main user roles.

### 4.1 Student

Students can:

- Log in using their provided accounts.
- Submit maintenance requests.
- Describe facility problems.
- Select a maintenance category.
- Provide building and room information.
- Upload photos of reported problems.
- View their submitted requests.
- Track request status and progress.
- Receive notifications about request updates.

### 4.2 Administrator

Administrators are responsible for managing the maintenance process.

They can:

- Manage student and maintenance staff accounts.
- View submitted maintenance requests.
- Review and approve or reject requests.
- Assign maintenance requests to staff members.
- Set request priorities.
- Monitor maintenance activities.
- View request reports and status information.

### 4.3 Maintenance Staff

Maintenance staff are responsible for handling assigned maintenance tasks.

They can:

- View their assigned maintenance requests.
- Access problem descriptions and locations.
- Update task progress.
- Change maintenance status.
- Add notes about maintenance activities.
- Upload completion photos.
- Mark tasks as resolved.

## 5. Core System Features

| Feature             | Description                                 |
| ------------------- | ------------------------------------------- |
| Authentication      | Secure login and role-based access          |
| User Management     | Administrator manages user accounts         |
| Request Submission  | Students report campus facility problems    |
| Photo Upload        | Attach photos to maintenance requests       |
| Request Tracking    | Monitor request status and progress         |
| Request Assignment  | Administrators assign tasks to staff        |
| Priority Management | Organize requests by priority               |
| Status Management   | Track maintenance progress                  |
| Notifications       | Inform users about important updates        |
| Reports             | Monitor maintenance activities and outcomes |

## 6. Maintenance Request Workflow

The intended maintenance workflow is:

1. A student logs into the application.
2. The student submits a maintenance request with a description, category, location, and optional photos.
3. The administrator reviews the submitted request.
4. The administrator approves or rejects the request.
5. If approved, the administrator assigns it to a maintenance staff member and sets its priority.
6. The maintenance staff member views the assigned task.
7. The staff member updates the task status while working.
8. Once the problem is fixed, the staff member marks the request as resolved.
9. The student can view the updated status of the request.

### Proposed Request Statuses

- `PENDING` – Request submitted and waiting for review.
- `UNDER_REVIEW` – Administrator is reviewing the request.
- `ASSIGNED` – Request assigned to maintenance staff.
- `IN_PROGRESS` – Maintenance work has started.
- `RESOLVED` – Maintenance problem has been fixed.
- `REJECTED` – Request has been rejected.

## 7. Technologies and Tools

The project uses the following technologies:

| Technology               | Purpose                           |
| ------------------------ | --------------------------------- |
| Kotlin                   | Main programming language         |
| Android Studio           | Android application development   |
| Jetpack Compose          | Modern Android user interface     |
| Firebase Authentication  | User authentication               |
| Cloud Firestore          | Cloud database                    |
| Firebase Cloud Storage   | Image and file storage            |
| Firebase Cloud Messaging | Push notifications                |
| Firebase Cloud Functions | Trusted backend operations        |
| Git and GitHub           | Version control and collaboration |

**Note:** Firebase services are being configured progressively. Some services may require additional setup or deployment before their functionality is available.

## 8. System Architecture

The application follows a layered architecture using the MVVM (Model-View-ViewModel) pattern.

### Main Architectural Layers

**1. Presentation Layer**
- Jetpack Compose screens.
- Navigation between application screens.
- User interaction and interface components.

**2. ViewModel Layer**
- Manages screen-related state.
- Processes user actions.
- Communicates with repositories.

**3. Data Layer**
- Repository classes.
- Data models.
- Firebase communication and data operations.

### Application Data Flow

```text
       User Interface
     (Jetpack Compose)
              |
              v
          ViewModel
              |
              v
          Repository
              |
              v
       Firebase Services
       /      |       \
      /       |        \
   Auth    Firestore   Storage
              |
         Cloud Functions
```

This architecture separates the user interface from business and data operations, making the application easier to maintain, test, and extend.

## 9. Security and Access Control

Security is an important part of the system.

The application is designed to support:

- Authentication for registered users.
- Role-based access for Students, Administrators, and Maintenance Staff.
- Firestore security rules to protect application data.
- Controlled access to maintenance requests.
- Secure handling of user information.
- Validation of maintenance operations.

Users should only be allowed to perform actions permitted by their assigned roles.

## 10. Project Vision and Expected Outcomes

The overall vision is to establish a more organized, transparent, and efficient campus facility maintenance process.

The expected outcomes include:

- Easier reporting of campus facility problems.
- Better communication between students, administrators, and maintenance staff.
- Improved organization and assignment of maintenance tasks.
- Greater visibility into maintenance request progress.
- Better accountability through request history and status tracking.
- Improved management of campus facilities.

In the future, the system could be extended with advanced reporting, maintenance analytics, and additional campus management features.

## 11. Project Structure

The Android application follows this general package structure:

```text
com.dbu.campusmaintenance/
│
├── data/
│   ├── model/
│   ├── repository/
│   └── remote/
│
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
│
├── ui/
│   ├── auth/
│   ├── student/
│   ├── admin/
│   ├── staff/
│   ├── navigation/
│   ├── components/
│   └── theme/
│
└── viewmodel/
```

The structure separates application data, business logic, user interfaces, and screen state management.

## 12. Installation and Setup

### Requirements

- Android Studio
- Kotlin support
- Android SDK
- A Firebase project
- Git

### Setup Instructions

1. Clone the repository:

   ```bash
   git clone https://github.com/mhirrt12/CampusFacilityMaintenance.git
   ```

2. Open the project in Android Studio.

3. Obtain the Firebase configuration file for the registered Android application.

4. Place `google-services.json` inside the `app/` directory.

5. Sync the project with Gradle.

6. Configure the required Firebase services and security rules.

7. Run the application on an Android emulator or physical Android device.

## 13. Development Status

This project is under active development.

The initial Android project structure and Firebase integration setup are in progress. Authentication, database operations, user-role workflows, request management, and other application features will be implemented and tested progressively.

## 14. Repository

**GitHub:** https://github.com/mhirrt12/CampusFacilityMaintenance

---

**Project:** Campus Facility Maintenance Request and Tracking System  
**Platform:** Android  
**Development Approach:** Kotlin, Jetpack Compose, MVVM, and Firebase