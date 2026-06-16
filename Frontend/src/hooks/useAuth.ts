import { useMutation } from "@tanstack/react-query";
import { authService } from "@/services/auth.service";
import { useNavigate } from "react-router-dom";
import { toast } from "react-toastify";

export const useAuth = () => {
  const navigate = useNavigate();
  const currentUser = (() => {
    try {
      return JSON.parse(localStorage.getItem("user") || "null");
    } catch {
      return null;
    }
  })();

  const loginMutation = useMutation({
    mutationFn: authService.login,
    onSuccess: (data) => {
      console.log("Login successful, data:", data);
      // Token đã được lưu trong authService.login
      // PublicRoute sẽ tự động redirect khi phát hiện token
      toast.success("Đăng nhập thành công!");
      navigate("/dashboard");
    },
    onError: (error: any) => {
      const message =
        error?.response?.data?.message || "Sai tài khoản hoặc mật khẩu";

      toast.error(message);
      console.error("Login error:", error);
    },
  });

  const registerMutation = useMutation({
    mutationFn: authService.register,
    onSuccess: () => {
      navigate("/dashboard");
    },
  });

  const logout = async () => {
    await authService.logout();
    navigate("/login");
  };

  return {
    login: loginMutation.mutate,
    register: registerMutation.mutate,
    logout,
    currentUser,
    isLoggingIn: loginMutation.isPending,
    isRegistering: registerMutation.isPending,
  };
};
