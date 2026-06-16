import axiosInstance from "@/lib/axios";

export interface Meeting {
    meeting_id: string;
    meeting_date: string;
    description: string;
    file_path: string | null;
    created_at?: string;
    updated_at?: string;
}

export interface DataReport {
    data_id: string;
    filename: string;
    chart_title: string;
    description: string;
    source?: string;
    created_at?: string;
}

export interface MeetingsResponse {
    status: string;
    data: Meeting[];
    total?: number;
}

export interface DataReportsResponse {
    status: string;
    data: DataReport[];
    total?: number;
}

export const meetingsService = {
    // Lấy danh sách meetings
    getMeetings: async (): Promise<Meeting[]> => {
        const response = await axiosInstance.get<MeetingsResponse>("/meetings");
        return response.data.data;
    },

    // Lấy meeting theo ID
    getMeetingById: async (id: string): Promise<Meeting> => {
        const response = await axiosInstance.get<{ status: string; data: Meeting }>(`/meetings/${id}`);
        return response.data.data;
    },

    // Lấy danh sách data analyst reports
    getDataReports: async (): Promise<DataReport[]> => {
        const response = await axiosInstance.get<DataReportsResponse>("/data-analyst/my-analyses");
        return response.data.data;
    },

    // Lấy data report theo ID
    getDataReportById: async (id: string): Promise<DataReport> => {
        const response = await axiosInstance.get<{ status: string; data: DataReport }>(`/data-analyst/data/${id}`);
        return response.data.data;
    },
};
