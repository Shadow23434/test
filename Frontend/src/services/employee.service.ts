import axiosInstance from "@/lib/axios";

export interface Employee {
  id: string;
  name: string;
  date_of_birth?: string | null;
  platform: number;
  uid_platform: string;
  user_id: string;
  created_at: string;
  updated_at: string;
}

export interface CreateEmployeeData {
  name: string;
  date_of_birth?: string;
  platform: number;
  uid_platform: string;
}

export interface UpdateEmployeeData {
  name?: string;
  date_of_birth?: string;
  platform?: number;
  uid_platform?: string;
}

export interface GetEmployeesResponse {
  status: string;
  data: Employee[];
}

export interface GetEmployeeResponse {
  status: string;
  data: Employee;
}

export interface CreateEmployeeResponse {
  status: string;
  message: string;
  data: Employee;
}

export interface UpdateEmployeeResponse {
  status: string;
  message: string;
  data: Employee;
}

export interface DeleteEmployeeResponse {
  status: string;
  message: string;
}

export const employeeService = {
  /**
   * Lấy danh sách employees của user hiện tại
   */
  getEmployees: async (): Promise<Employee[]> => {
    const response = await axiosInstance.get<GetEmployeesResponse>("/employees");
    return response.data.data;
  },

  /**
   * Lấy thông tin chi tiết một employee
   * @param id - ID của employee
   */
  getEmployeeById: async (id: string): Promise<Employee> => {
    const response = await axiosInstance.get<GetEmployeeResponse>(
      `/employees/${id}`
    );
    return response.data.data;
  },

  /**
   * Tạo employee mới
   * @param data - Dữ liệu employee mới
   */
  createEmployee: async (data: CreateEmployeeData): Promise<Employee> => {
    const response = await axiosInstance.post<CreateEmployeeResponse>(
      "/employees",
      data
    );
    return response.data.data;
  },

  /**
   * Cập nhật thông tin employee
   * @param id - ID của employee
   * @param data - Dữ liệu cần cập nhật
   */
  updateEmployee: async (
    id: string,
    data: UpdateEmployeeData
  ): Promise<Employee> => {
    const response = await axiosInstance.put<UpdateEmployeeResponse>(
      `/employees/${id}`,
      data
    );
    return response.data.data;
  },

  /**
   * Xóa employee
   * @param id - ID của employee
   */
  deleteEmployee: async (id: string): Promise<void> => {
    await axiosInstance.delete<DeleteEmployeeResponse>(`/employees/${id}`);
  },
};
