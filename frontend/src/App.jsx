import { BrowserRouter, Routes, Route } from "react-router-dom";

import UploadResume from "./pages/UploadResume";
import SharedReport from "./pages/SharedReport.jsx";
import Home from "./pages/Home.jsx";
import Progress from "./pages/Progress.jsx";
import Profile from "./pages/Profile.jsx";
import ResumeAnalysis from "./pages/ResumeAnalysis";
import InterviewRoom from "./pages/InterviewRoom";
import Dashboard from "./pages/Dashboard.jsx";
import FinalReport from "./pages/FinalReport";
import InterviewSetup from "./pages/InterviewSetup.jsx";
import InterviewHistory from "./pages/InterviewHistory.jsx";
import InterviewConfigure from "./pages/InterviewConfigure.jsx";
import MyInterviews from "./pages/MyInterviews.jsx";
import Navbar from "./components/Navbar.jsx";
import ColorModeProvider from "./ColorModeProvider.jsx";
import ToastProvider from "./ToastProvider.jsx";
import AuthPage from "./pages/AuthPage.jsx";
import { AuthProvider } from "./auth/AuthContext.jsx";
import ProtectedRoute from "./auth/ProtectedRoute.jsx";

function App() {
  return (
      <ColorModeProvider>
        <ToastProvider>
          <BrowserRouter>
            <AuthProvider>
              <Routes>
                <Route path="/login" element={<AuthPage mode="login" />} />
                <Route path="/register" element={<AuthPage mode="register" />} />
                <Route path="/shared/:token" element={<SharedReport />} />
                <Route path="*" element={<ProtectedRoutes />} />
              </Routes>
            </AuthProvider>
          </BrowserRouter>
        </ToastProvider>
      </ColorModeProvider>
  );
}

function ProtectedRoutes() {
  return (
      <ProtectedRoute>
        <Navbar />
        <Routes>
          <Route path="/interviews" element={<MyInterviews />} />
          <Route path="/" element={<Home />} />
          <Route path="/upload" element={<UploadResume />} />
          <Route path="/progress" element={<Progress />} />
          <Route path="/profile" element={<Profile />} />

          <Route
              path="/analysis/:resumeId"
              element={<ResumeAnalysis />}
          />

            <Route
                path="/configure/:resumeId"
                element={<InterviewConfigure />}
            />

            <Route
                path="/setup/:sessionId"
                element={<InterviewSetup />}
            />

          <Route
              path="/interview/:sessionId"
              element={<InterviewRoom />}
          />

          <Route
              path="/dashboard/:sessionId"
              element={<Dashboard />}
          />

          <Route
              path="/report/:sessionId"
              element={<FinalReport />}
          />
            <Route
                path="/history/:sessionId"
                element={<InterviewHistory />}
            />
        </Routes>
      </ProtectedRoute>
  );
}

export default App;