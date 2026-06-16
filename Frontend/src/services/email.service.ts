import axiosInstance from "@/lib/axios";

export interface Email {
  id: string;
  email_id: string;
  user_id: string;
  description: string;
  is_seen: boolean;
  status: string;
  created_at: string;
  updated_at: string;
  received_at?: string;
  sender?: string;
  subject?: string;
  link?: string;
}

export interface PaginationMetadata {
  total: number;
  page: number;
  limit: number;
  totalPages: number;
}

export interface EmailListResponse {
  status: string;
  data: Email[];
  pagination: PaginationMetadata;
}

export interface GetEmailsParams {
  page?: number;
  limit?: number;
  status?: string;
  date?: string;
}

export interface UpdateSeenRequest {
  emailId: string;
  isSeen: boolean;
}

export interface UpdateSeenResponse {
  status: string;
  message: string;
}

export interface GmailEmail {
  email_id: string;
  subject: string;
  from: string;
  to: string;
  date: string | null;
  snippet: string;
  body: string;
  body_html: string;
  error?: string;
}

export interface FetchFullEmailsResponse {
  emails: GmailEmail[];
}

export const emailService = {
  getEmails: async (params?: GetEmailsParams): Promise<{ data: Email[]; pagination: PaginationMetadata }> => {
    const response = await axiosInstance.get<EmailListResponse>("/gmail/list", { params });
    return { data: response.data.data, pagination: response.data.pagination };
  },

  updateSeen: async (
    emailId: string,
    isSeen: boolean
  ): Promise<UpdateSeenResponse> => {
    const response = await axiosInstance.patch<UpdateSeenResponse>(
      "/gmail/update-seen",
      { emailId, isSeen }
    );
    return response.data;
  },

  fetchFullEmails: async (userId: string): Promise<GmailEmail[]> => {
    const response = await axiosInstance.post<FetchFullEmailsResponse>(
      "/gmail/fetch-full",
      { userId }
    );
    return response.data.emails;
  },
};

