import axiosInstance from "@/lib/axios";

export interface Request {
    id: string;
    user_id: string;
    task_id: string;
    description: string;
    task_description?: string;
    employee_name?: string;
    employee_id?: string;
    platform?: number;
    created_at: string;
}

export interface PaginationMetadata {
    total: number;
    page: number;
    limit: number;
    totalPages: number;
}

export interface GetRequestsParams {
    page?: number;
    limit?: number;
    employeeId?: string;
    date?: string;
}

export interface GetRequestsResponse {
    status: string;
    data: Request[];
    pagination: PaginationMetadata;
}

export const requestService = {
    getRequests: async (params?: GetRequestsParams): Promise<{ data: Request[]; pagination: PaginationMetadata }> => {
        const response = await axiosInstance.get<GetRequestsResponse>("/requests", { params });
        return { data: response.data.data, pagination: response.data.pagination };
    },

    getRequestById: async (id: string): Promise<Request> => {
        const response = await axiosInstance.get(`/requests/${id}`);
        return response.data.data;
    },
};
