import axiosInstance from "@/lib/axios";

export interface ChartData {
  type: "bar" | "line" | "pie" | "scatter";
  title: string;
  x_field: string;
  y_field: string;
  x_label: string;
  y_label: string;
  data: Array<{
    x: string | number;
    y: number;
  }>;
}

export interface UploadResponse {
  success?: boolean;
  message: string;
  data_id: string;
  all_fields?: string[];
  selected_field?: string;
  reason?: string;
  main_chart?: ChartData;
  trend_chart?: ChartData & { has_time_data?: boolean };
  // Backward compatibility
  chart?: ChartData;
  insight: string;
  recommendation: string;
  error?: string;
}

export interface AnalyzedDataResponse {
  message: string;
  data_id: string;
  filename: string;
  source: string;
  main_chart?: ChartData;
  trend_chart?: ChartData & { has_time_data?: boolean };
  chart: ChartData | null; // backward compatibility
  insight?: string;
  recommendation?: string;
  description: string;
  total_rows: number;
  headers: string[];
  preview: any[];
}

export interface AskAIResponse {
  message: string;
  answer: string;
}

export interface ListByDateItem {
  data_id: string;
  filename: string;
  created_at: string;
  chart_title: string;
}

export interface ListByDateResponse {
  status: string;
  data: ListByDateItem[];
}

export interface AnalysisSummary {
  data_id: string;
  filename: string;
  source: string;
  chart_type: string;
  chart_title: string;
  description: string;
  created_at: string;
}

export interface MyAnalysesResponse {
  status: string;
  total: number;
  data: AnalysisSummary[];
}

export const dataAnalystService = {
  uploadAndAnalyze: async (file: File): Promise<UploadResponse> => {
    const formData = new FormData();
    formData.append("file", file);
    const { data } = await axiosInstance.post<UploadResponse>(
      "/data-analyst/upload",
      formData,
      {
        headers: {
          "Content-Type": "multipart/form-data",
        },
      }
    );
    return data;
  },

  // Upload và chờ task hoàn thành (polling không timeout)
  uploadAndAnalyzeWithPolling: async (
    file: File,
    options?: { pollInterval?: number }
  ): Promise<UploadResponse> => {
    const formData = new FormData();
    formData.append("file", file);
    // Gửi request upload
    const { data } = await axiosInstance.post<any>(
      "/data-analyst/upload",
      formData,
      {
        headers: { "Content-Type": "multipart/form-data" },
      }
    );

    console.log("📤 Upload response:", data);

    // Nếu backend trả về kết quả luôn (không phải async)
    // Kiểm tra cả main_chart và chart (backward compat)
    if (
      data.status === "done" ||
      (data.data_id && (data.main_chart || data.chart))
    ) {
      console.log("✅ Direct response (no polling needed)");
      return data;
    }

    // Nếu backend trả về trạng thái pending, thực hiện polling không timeout
    const dataId = data.data_id;
    const pollInterval = options?.pollInterval || 3000;
    while (true) {
      await new Promise((r) => setTimeout(r, pollInterval));
      try {
        const res = await axiosInstance.get<any>(
          `/data-analyst/data/${dataId}`
        );
        console.log("🔄 Polling response:", res.data);
        if (
          res.data &&
          (res.data.main_chart || res.data.chart || res.data.status === "done")
        ) {
          // Đã xong, trả về dữ liệu
          console.log("✅ Polling completed");
          return {
            ...res.data,
            data_id: dataId,
          };
        }
      } catch (err) {
        // Nếu lỗi, tiếp tục polling
      }
    }
  },

  getAnalyzedData: async (dataId: string): Promise<AnalyzedDataResponse> => {
    const { data } = await axiosInstance.get<AnalyzedDataResponse>(
      `/data-analyst/data/${dataId}`
    );
    return data;
  },

  listByDate: async (date: string): Promise<ListByDateItem[]> => {
    const { data } = await axiosInstance.get<ListByDateResponse>(
      "/data-analyst/list",
      { params: { date } }
    );
    return data.data;
  },

  askAI: async (dataId: string, question: string): Promise<AskAIResponse> => {
    const { data } = await axiosInstance.post<AskAIResponse>(
      `/data-analyst/ask/${dataId}`,
      { question }
    );
    return data;
  },

  // Lấy tất cả các phân tích của user (để xem lại biểu đồ)
  getMyAnalyses: async (): Promise<AnalysisSummary[]> => {
    const { data } = await axiosInstance.get<MyAnalysesResponse>(
      "/data-analyst/my-analyses"
    );
    return data.data;
  },
};
