import axiosInstance from "@/lib/axios";

export interface PlatformConfig {
    bot_token?: string;
    webhook_secret?: string;
}

export interface BotConfig {
    telegram?: PlatformConfig;
    zalo?: PlatformConfig;
    slack?: PlatformConfig;
    [key: string]: PlatformConfig | undefined; // Allow dynamic platforms
}

export const botConfigService = {
    async getBotConfig(): Promise<BotConfig> {
        try {
            const profile = await axiosInstance.get("/auth/profile");
            const userId = profile.data?.data?.userId;

            if (!userId) {
                console.error("User ID not found in profile response:", profile.data);
                throw new Error("User not authenticated");
            }

            const response = await axiosInstance.get(`/bot-config?userId=${userId}`);
            return response.data.config;
        } catch (error) {
            console.error("Error fetching bot config:", error);
            throw error;
        }
    },

    async updateBotConfig(config: BotConfig): Promise<void> {
        try {
            const profile = await axiosInstance.get("/auth/profile");
            const userId = profile.data?.data?.userId;

            if (!userId) {
                console.error("User ID not found in profile response:", profile.data);
                throw new Error("User not authenticated");
            }

            await axiosInstance.put("/bot-config", {
                userId,
                platformConfigs: config,
            });
        } catch (error) {
            console.error("Error updating bot config:", error);
            throw error;
        }
    },

    async getPlatformUpdates(platform: 'telegram' | 'zalo'): Promise<any> {
        const profile = await axiosInstance.get("/auth/profile");
        const userId = profile.data?.data?.userId;

        if (!userId) {
            throw new Error("User not authenticated");
        }

        const response = await axiosInstance.post("/bot-config/updates", {
            userId,
            platform
        });
        return response.data.data;
    },

    async setZaloWebhook(webhookUrl: string): Promise<any> {
        const profile = await axiosInstance.get("/auth/profile");
        const userId = profile.data?.data?.userId;

        if (!userId) {
            throw new Error("User not authenticated");
        }

        const response = await axiosInstance.post("/bot-config/set-zalo-webhook", {
            userId,
            webhookUrl
        });
        return response.data;
    }
};
