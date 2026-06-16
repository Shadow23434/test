import axiosInstance from "@/lib/axios";

export interface Task {
  task_id: string;
  task_id_platfrom?: string;
  description: string;
  priority: string;
  assignee: string;
  created_at: string;
  updated_at: string;
}

export interface PaginationMetadata {
  total: number;
  page: number;
  limit: number;
  totalPages: number;
}

export interface GetTasksResponse {
  status: string;
  tasks: Task[];
  pagination: PaginationMetadata;
}

export interface GetTasksParams {
  userId: string;
  page?: number;
  limit?: number;
  priority?: string;
  assignee?: string;
  date?: string;
}

export const taskService = {
  /**
   * Lấy danh sách tasks của user
   * @param params - Parameters for fetching tasks
   */
  getTasks: async (params: GetTasksParams): Promise<{ tasks: Task[]; pagination: PaginationMetadata }> => {
    const response = await axiosInstance.get<GetTasksResponse>("/tasks", {
      params,
    });
    return { tasks: response.data.tasks, pagination: response.data.pagination };
  },

  /**
   * Cập nhật trạng thái task
   * @param userId - ID của user
   * @param taskId - ID của task
   * @param status - Trạng thái mới (pending, in_progress, done, cancelled)
   */
  completeTask: async (
    userId: string,
    taskId: string,
    status: string
  ): Promise<void> => {
    await axiosInstance.put("/tasks/complete", {
      userId,
      taskId,
      status,
    });
  },

  /**
   * Cập nhật thông tin task
   */
  updateTask: async (
    userId: string,
    taskId: string,
    data: { description?: string; priority?: string; assignee?: string }
  ): Promise<void> => {
    await axiosInstance.put("/tasks/update", {
      userId,
      taskId,
      ...data,
    });
  },

  /**
   * Gửi nhắc nhở cho danh sách tasks
   */
  sendReminders: async (userId: string, taskIds: string[]): Promise<any> => {
    const response = await axiosInstance.post("/tasks/reminders", {
      userId,
      taskIds,
    });
    return response.data;
  },
};

