# Clinic Patient Register 

An Android-based patient registration and management application developed for **Afya Bora Health Centre**. The application helps healthcare staff register, search, update, view, and manage patient records digitally.

## 📌 Project Overview

The Clinic Patient Register replaces manual patient record management with a simple Android application. It provides a user-friendly interface for maintaining patient information and uses Firebase Cloud Firestore for cloud-based data storage.

## ✨ Features

- **Register Patients:** Add new patients with validated personal and admission details.
- **Search Patients:** Find patient records using their unique patient ID.
- **View Patients:** Display registered patients in a RecyclerView.
- **Update Records:** Modify patient phone numbers, wards, and admission status.
- **Delete Records:** Remove patient records with confirmation.
- **Data Validation:** Validate patient details before saving.
- **Cloud Database:** Store and retrieve patient records using Firebase Cloud Firestore.
- **Real-Time Updates:** Listen for database changes and refresh displayed records.

## 🛠️ Technologies Used

| Technology | Purpose |
|---|---|
| Java | Android application development |
| XML | User interface design |
| Android Studio | Development environment |
| Firebase Cloud Firestore | Cloud database |
| RecyclerView | Displaying patient records |
| Gradle | Project build and dependency management |

## 📋 Patient Information

The application manages the following patient details:

- Patient ID
- Full Name
- Gender
- Age
- Phone Number
- Ward
- Admission Status

Patient IDs follow the format `P0001`, `P0002`, and so on.

## 🏥 Available Wards

- Outpatient
- Maternity
- Paediatrics
- Surgical

## ⚙️ Installation and Setup

1. Clone this repository:

   ```bash
   git clone https://github.com/Ally622/Clinic-Patient-Register.git
   ```

2. Open Android Studio.
3. Select **Open** and choose the cloned project folder.
4. Allow Gradle to sync.
5. Configure Firebase:
   - Create or select a Firebase project.
   - Register the Android application using its package name.
   - Add the appropriate `google-services.json` file to the `app/` directory.
   - Enable Cloud Firestore.
6. Configure the required Firestore security rules.
7. Connect an Android device or start an emulator.
8. Build and run the application.

## 🔐 Security

Firebase configuration files and local development settings are excluded from this repository using `.gitignore`.

For deployment, configure appropriate Firestore security rules to protect patient information. Do not use permissive test-mode rules in production.

## 👩‍💻 Developer

**Alisha Cherono**

Computer Science Student | Android Developer

- GitHub: [@Ally622](https://github.com/Ally622)
- Project Repository: [Clinic Patient Register](https://github.com/Ally622/Clinic-Patient-Register)

## 📄 License

This project was developed for academic purposes.
