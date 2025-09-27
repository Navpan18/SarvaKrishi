# CropCare - AI-Powered Agricultural Disease Detection App

## Overview
CropCare (Sarva) is a comprehensive Android application designed for agriculturists to manage crop diseases, monitor weather conditions, and access crop management tools. The app combines artificial intelligence, machine learning, and real-time data to provide farmers with actionable insights for better crop management.

## 🌟 Key Features

### 1. AI-Powered Disease Detection
- **Offline Prediction**: Uses TensorFlow Lite models for local disease detection
- **Online Prediction**: API-based disease detection with detailed remedies
- **Multi-Crop Support**: Supports 15+ crops including Rice, Apple, Tomato, Corn, etc.
- **Image Processing**: Camera capture and gallery selection with image cropping

### 2. Weather Integration
- **Real-time Weather**: GPS-based weather data using OpenWeatherMap API
- **Weather Charts**: Interactive temperature charts using MPAndroidChart
- **Localized Weather**: Multi-language weather descriptions

### 3. Crop Management
- **My Crops**: Personal crop selection and management
- **Crop Doctor**: Disease diagnosis for selected crops
- **Model Downloads**: Dynamic TensorFlow Lite model downloading per crop

### 4. Multi-language Support
- **Localization**: English and Hindi support with automatic locale detection
- **Localized Content**: Disease information, UI elements, and remedies in local languages

## 🏗️ Architecture

### Technology Stack
- **Language**: Kotlin
- **UI Framework**: Android Views with ViewBinding
- **Architecture**: MVVM with LiveData
- **Dependency Injection**: Dagger Hilt
- **AI/ML**: TensorFlow Lite
- **Networking**: OkHttp3
- **Charts**: MPAndroidChart
- **Authentication**: Firebase Auth
- **Image Processing**: Android CropImage library

### Project Structure
```
app/
├── src/main/java/com/reinvent/sarva/
│   ├── ui/                          # UI Components
│   │   ├── home/                    # Home screen and weather
│   │   ├── crops/                   # Crop selection and management
│   │   ├── cropdoctor/             # Disease diagnosis
│   │   ├── prediction/             # Offline/Online prediction
│   │   ├── auth/                   # Authentication
│   │   └── camera/                 # Image capture
│   ├── classifier/                 # AI/ML components
│   ├── utils/                      # Utility classes
│   └── input/                      # Image preprocessing
├── src/main/res/                   # Resources
└── src/main/assets/               # TensorFlow Lite models
```

## 🚀 Setup Instructions

### Prerequisites
- Android Studio Arctic Fox or later
- Android SDK API 28+
- Java 11+
- Firebase project setup

### Installation Steps

1. **Clone the Repository**
   ```bash
   git clone https://github.com/your-repo/cropcare-main.git
   cd cropcare-main
   ```

2. **Firebase Setup**
   - Create a Firebase project
   - Enable Authentication
   - Download `google-services.json` and place in `app/` directory

3. **API Keys Configuration**
   - OpenWeatherMap API key (replace in `WeatherUtils.kt`)
   - Disease detection API endpoints (configure in prediction activities)

4. **Build and Run**
   ```bash
   ./gradlew assembleDebug
   ```

### Required Permissions
- `CAMERA`: For plant image capture
- `READ_EXTERNAL_STORAGE`: For gallery image selection
- `ACCESS_FINE_LOCATION`: For weather data
- `INTERNET`: For API calls and model downloads

## 📱 App Flow and Features

### 1. Authentication Flow
- Firebase-based email/password authentication
- Language selection during login
- Automatic user session management

### 2. Home Dashboard
- Weather information with GPS location
- Temperature charts and forecasts
- Quick access to crop management
- Personalized farmer greeting

### 3. Crop Management Workflow
```
All Crops → Select Crops → My Crops → Crop Doctor → Disease Detection
```

### 4. Disease Detection Process
```
Image Capture/Select → Preprocessing → AI Model → Disease Identification → Treatment Recommendations
```

## 🔧 Configuration

### Model Configuration
- Models stored in `app/src/main/assets/`
- Dynamic model downloading from Firebase ML
- Crop-specific model loading
- Support for 39+ disease classes

### API Endpoints
- Weather API: `https://api.openweathermap.org/data/2.5/weather`
- Disease Detection API: `https://navpan2-sarva-ai-back.hf.space/`
- Supports multiple language responses

## 🧪 Testing
- Unit tests in `app/src/test/`
- Instrumented tests in `app/src/androidTest/`
- Manual testing procedures for AI model accuracy

## 🌐 Internationalization
- String resources in `res/values/strings.xml`
- Hindi translations in `res/values-hi/strings.xml`
- Runtime language switching capability

## 📊 Supported Crops and Diseases

### Crops (15+):
Apple, Blueberry, Cherry, Corn, Grape, Orange, Peach, Pepperbell, Potato, Raspberry, Rice, Soybean, Squash, Strawberry, Tomato

### Disease Categories:
- Fungal infections (Blight, Rust, Scab)
- Bacterial diseases (Bacterial spot, Canker)
- Viral infections (Mosaic, Yellowing)
- Healthy plant identification

## 🔮 Future Enhancements
- IoT sensor integration
- Crop yield prediction
- Market price integration
- Community features for farmers
- Advanced analytics dashboard

## 🤝 Contributing
1. Fork the repository
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open Pull Request

## 📄 License
This project is licensed under the MIT License - see the LICENSE file for details.

## 📞 Support
For support and queries, contact the development team or create an issue in the repository.

---
*Empowering farmers with AI-driven agricultural solutions* 🌾
