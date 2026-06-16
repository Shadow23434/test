import { useEffect, useState } from "react";
import { Toaster } from "@/components/ui/toaster";
import { Toaster as Sonner } from "@/components/ui/sonner";
import { ToastContainer } from "react-toastify";
import { TooltipProvider } from "@/components/ui/tooltip";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { BrowserRouter, Routes, Route, Navigate, useNavigate, useLocation } from "react-router-dom";
import Index from "./pages/Index";
import Login from "./pages/Login";
import SignUp from "./pages/SignUp";
import Dashboard from "./pages/Dashboard";
import Emails from "./pages/Emails";
import Tasks from "./pages/Tasks";
import DataAnalysis from "./pages/DataAnalysis";
import Meetings from "./pages/Meetings";
import Profile from "./pages/Profile";
import NotFound from "./pages/NotFound";

const queryClient = new QueryClient({
  defaultOptions: {
    queries: {
      refetchOnWindowFocus: false,
      retry: 1,
    },
  },
});

const ProtectedRoute = ({ children }: { children: React.ReactNode }) => {
  const token = localStorage.getItem("accessToken");

  if (!token) {
    return <Navigate to="/login" replace />;
  }

  return <>{children}</>;
};

const PublicRoute = ({ children }: { children: React.ReactNode }) => {
  const navigate = useNavigate();
  const [token, setToken] = useState(localStorage.getItem("accessToken"));

  useEffect(() => {
    console.log("🔍 PublicRoute: useEffect triggered");

    // Check token on mount and when localStorage changes
    const checkToken = () => {
      const currentToken = localStorage.getItem("accessToken");
      console.log("🔍 PublicRoute: Checking token...", currentToken ? "Token found!" : "No token");
      setToken(currentToken);

      if (currentToken) {
        console.log("✅ PublicRoute: Token detected, redirecting to dashboard");
        navigate("/dashboard", { replace: true });
      }
    };

    checkToken();

    // Listen for storage events (from other tabs)
    window.addEventListener("storage", checkToken);

    // Poll for changes in the same tab (check every 100ms for 3 seconds)
    const interval = setInterval(checkToken, 100);
    const timeout = setTimeout(() => {
      console.log("⏰ PublicRoute: Stopping polling");
      clearInterval(interval);
    }, 3000);

    return () => {
      window.removeEventListener("storage", checkToken);
      clearInterval(interval);
      clearTimeout(timeout);
    };
  }, [navigate]);

  if (token) {
    console.log("🚀 PublicRoute: Rendering Navigate to dashboard");
    return <Navigate to="/dashboard" replace />;
  }

  console.log("📄 PublicRoute: Rendering children (login page)");
  return <>{children}</>;
};

// Component chuyển hướng tự động nếu đã có token
const AuthRedirector = () => {
  const navigate = useNavigate();
  const location = useLocation();
  useEffect(() => {
    const token = localStorage.getItem("accessToken");
    if (
      token &&
      (location.pathname === "/" ||
        location.pathname === "/login" ||
        location.pathname === "/signup")
    ) {
      navigate("/dashboard", { replace: true });
    }
  }, [location, navigate]);
  return null;
};

const App = () => (
  <BrowserRouter>
    <AuthRedirector />
    <QueryClientProvider client={queryClient}>
      <TooltipProvider>
        <Toaster />
        <Sonner />
        <ToastContainer />
        <Routes>
          <Route path="/" element={<Index />} />
          <Route
            path="/login"
            element={
              <PublicRoute>
                <Login />
              </PublicRoute>
            }
          />
          <Route
            path="/signup"
            element={
              <PublicRoute>
                <SignUp />
              </PublicRoute>
            }
          />
          <Route
            path="/dashboard"
            element={
              <ProtectedRoute>
                <Dashboard />
              </ProtectedRoute>
            }
          />
          <Route
            path="/emails"
            element={
              <ProtectedRoute>
                <Emails />
              </ProtectedRoute>
            }
          />
          <Route
            path="/tasks"
            element={
              <ProtectedRoute>
                <Tasks />
              </ProtectedRoute>
            }
          />
          <Route
            path="/data-analysis"
            element={
              <ProtectedRoute>
                <DataAnalysis />
              </ProtectedRoute>
            }
          />
          <Route
            path="/meetings"
            element={
              <ProtectedRoute>
                <Meetings />
              </ProtectedRoute>
            }
          />
          <Route
            path="/profile"
            element={
              <ProtectedRoute>
                <Profile />
              </ProtectedRoute>
            }
          />
          <Route path="*" element={<NotFound />} />
        </Routes>
      </TooltipProvider>
    </QueryClientProvider>
  </BrowserRouter>
);

export default App;
