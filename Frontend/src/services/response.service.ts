import axiosInstance from "@/lib/axios";

export interface Response {
    id: string;
    request_id: string;
    employee_id: string;
    employee_name?: string;
    task_description?: string;
    description: string;
    platform?: number;
    message_id?: string;
    created_at: string;
}

export interface PaginationMetadata {
    total: number;
    page: number;
    limit: number;
    totalPages: number;
}

export interface GetResponsesParams {
    page?: number;
    limit?: number;
    employeeId?: string;
    date?: string;
}

export interface GetResponsesResponse {
    status: string;
    data: Response[];
    pagination: PaginationMetadata;
}

export const responseService = {
    getResponses: async (params?: GetResponsesParams): Promise<{ data: Response[]; pagination: PaginationMetadata }> => {
        const response = await axiosInstance.get<GetResponsesResponse>("/responses", { params });
        return { data: response.data.data, pagination: response.data.pagination };
    },

    getResponsesByRequest: async (requestId: string): Promise<Response[]> => {
        const response = await axiosInstance.get(`/responses/request/${requestId}`);
        return response.data.data;
    },
};
