import axiosInstance from "@/lib/axios";

export interface DashboardStats {
  userInfo: {
    id: string;
    gmail: string;
    name: string;
    phone_number: string;
    date_of_birth: string;
  };
  unreadEmails: number;
  pendingTasks: number;
  dataReports: number;
  todayDataReports: number;
  upcomingMeetings: number;
  recentActivity: Array<{
    action: string;
    time: string;
    type: string;
    status: string;
  }>;
}

export const dashboardService = {
  getStats: async (): Promise<DashboardStats> => {
    console.log("📡 Calling API: /dashboard/stats");
    console.log(
      "📡 Base URL:",
      import.meta.env.VITE_API_URL || "http://localhost:5000/api"
    );
    console.log(
      "📡 Full URL: " +
        (import.meta.env.VITE_API_URL || "http://localhost:5000/api") +
        "/dashboard/stats"
    );
    const response = await axiosInstance.get<{
      status: string;
      data: DashboardStats;
    }>("/dashboard/stats");
    console.log("📡 API Response:", response.data);
    return response.data.data;
  },
};
