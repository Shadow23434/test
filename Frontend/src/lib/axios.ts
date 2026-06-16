import axios from "axios";

const axiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_URL || "http://localhost:5000/api",
  withCredentials: true,
  timeout: 30 * 60 * 1000, // 30 phút
  headers: {
    "Content-Type": "application/json",
  },
});

let isRefreshing = false;
let failedQueue: any[] = [];

const processQueue = (error: any, token: string | null = null) => {
  failedQueue.forEach((prom) => {
    if (error) {
      prom.reject(error);
    } else {
      prom.resolve(token);
    }
  });

  failedQueue = [];
};
// lib/axios.ts
axiosInstance.interceptors.response.use(
  (response) => response,
  async (error) => {
    const originalRequest = error.config;

    // Không retry nữa
    if (originalRequest._retry) {
      return Promise.reject(error);
    }

    const status = error.response?.status;

    // Chỉ xử lý khi 401 (token expired)
    if (status !== 401) {
      return Promise.reject(error);
    }

    originalRequest._retry = true;

    const isGoogleEndpoint =
      originalRequest.url?.includes("/google") ||
      originalRequest.url?.includes("/gmail");

    if (isRefreshing) {
      // Nếu đang refresh -> đẩy request vào queue
      return new Promise((resolve, reject) => {
        failedQueue.push({
          resolve: (token: string) => {
            originalRequest.headers.Authorization = `Bearer ${token}`;
            resolve(axiosInstance(originalRequest));
          },
          reject,
        });
      });
    }

    isRefreshing = true;

    try {
      let newAccessToken = null;
      let googleRefreshSuccess = true;
      let accessRefreshSuccess = true;

      // Nếu lỗi từ Google endpoint → thử refresh Google token
      if (isGoogleEndpoint) {
        try {
          await axios.post(
            `${axiosInstance.defaults.baseURL}/auth/google/refresh-token`,
            {},
            { withCredentials: true }
          );
        } catch (err) {
          googleRefreshSuccess = false;
        }
      } else {
        // Nếu không phải Google request → thử refresh AccessToken
        try {
          const { data } = await axios.post(
            `${axiosInstance.defaults.baseURL}/auth/refresh`,
            {},
            { withCredentials: true }
          );

          newAccessToken = data.accessToken;
          if (newAccessToken)
            localStorage.setItem("accessToken", newAccessToken);
        } catch (err) {
          accessRefreshSuccess = false;
        }
      }

      // Nếu FAIL refresh 1 trong 2
      if (!googleRefreshSuccess || !accessRefreshSuccess) {
        processQueue("Refresh failed", null);
        isRefreshing = false;

        window.location.href = "/login";
        return Promise.reject(error);
      }

      // Nếu refresh thành công
      processQueue(null, newAccessToken);
      isRefreshing = false;

      if (newAccessToken)
        originalRequest.headers.Authorization = `Bearer ${newAccessToken}`;

      return axiosInstance(originalRequest);
    } catch (err) {
      processQueue(err, null);
      isRefreshing = false;

      window.location.href = "/login";
      return Promise.reject(err);
    }
  }
);

axiosInstance.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem("accessToken");
    if (token) {
      config.headers.Authorization = `Bearer ${token}`;
    }
    return config;
  },
  (error) => Promise.reject(error)
);
export default axiosInstance;
