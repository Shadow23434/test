import axiosInstance from "@/lib/axios";

export interface LoginCredentials {
  gmail: string;
  password: string;
}

export interface RegisterData {
  gmail: string;
  password: string;
  fullName: string;
  phone?: string;
  date?: string; // ISO date string (YYYY-MM-DD)
}

export interface AuthResponse {
  user: {
    id: string;
    email: string;
    name: string;
  };
  accessToken: string;
}

export interface ProfileApiResponse {
  status: string;
  data: {
    userId: string;
    gmail: string;
    fullName: string;
    phone?: string | null;
    date?: string | null;
  };
}

export interface VerifyEmailRequestBody {
  client_id: string;
  client_secret: string;
}

export interface VerifyEmailResponse {
  status: string;
  message: string;
  url: string;
}

export interface ChangePasswordBody {
  oldPassword: string;
  newPassword: string;
  confirmPassword: string;
}

export interface RegisterResponse {
  status: string;
  message: string;
  data: {
    userId: string;
    gmail: string;
    fullName: string;
    phone?: string | null;
    date?: string | null;
    createdAt: string;
  };
}

export interface GoogleStatusResponse {
  status: string;
  data: {
    verified: boolean;
    clientIdMasked?: string | null;
    updatedAt?: string | null;
  };
}

export const authService = {
  login: async (credentials: LoginCredentials): Promise<AuthResponse> => {
    const { data } = await axiosInstance.post("/auth/login", credentials);

    // ✅ Lưu token vào localStorage (token nằm trong data.data)
    if (data.data?.accessToken) {
      localStorage.setItem("accessToken", data.data.accessToken);
      console.log("✅ Token saved to localStorage:", data.data.accessToken.substring(0, 20) + "...");
    }

    // ✅ Lưu refresh token
    if (data.data?.refreshToken) {
      localStorage.setItem("refreshToken", data.data.refreshToken);
    }

    // ✅ Lưu thông tin user để hiển thị trên UI
    if (data.data) {
      const user = {
        userId: data.data.userId,
        gmail: data.data.gmail,
        fullName: data.data.fullName,
      };
      localStorage.setItem("user", JSON.stringify(user));
      console.log("✅ User info saved to localStorage:", user);
    }

    return data;
  },

  register: async (userData: RegisterData): Promise<RegisterResponse> => {
    const { data } = await axiosInstance.post<RegisterResponse>(
      "/auth/register",
      userData
    );
    return data;
  },

  logout: async () => {
    localStorage.removeItem("accessToken");
    localStorage.removeItem("user");
    // Nếu backend có route logout để xóa session, gọi thêm:
    // await axiosInstance.post('/auth/logout');
  },

  getProfile: async (): Promise<ProfileApiResponse["data"]> => {
    const { data } = await axiosInstance.get<ProfileApiResponse>(
      "/auth/profile"
    );
    return data.data;
  },

  verifyOAuth2: async (
    payload: VerifyEmailRequestBody
  ): Promise<VerifyEmailResponse> => {
    const { data } = await axiosInstance.post<VerifyEmailResponse>(
      "/auth/verify-email",
      payload
    );
    return data;
  },

  updateEmail: async (newEmail: string) => {
    await axiosInstance.post("/auth/update-email", { newEmail });
  },

  changePassword: async (body: ChangePasswordBody) => {
    await axiosInstance.post("/auth/changepassword", body);
  },

  getGoogleStatus: async (): Promise<GoogleStatusResponse["data"]> => {
    const { data } = await axiosInstance.get<GoogleStatusResponse>(
      "/auth/google/status"
    );
    return data.data;
  },

  unlinkGoogle: async (): Promise<void> => {
    await axiosInstance.post("/auth/google/unlink", {});
  },
};
