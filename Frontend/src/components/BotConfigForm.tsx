import { useState } from "react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Button } from "@/components/ui/button";
import { BotConfig, botConfigService } from "@/services/botConfig.service";
import { toast } from "sonner";
import { Loader2, Link as LinkIcon } from "lucide-react";

interface BotConfigFormProps {
    botConfig: BotConfig;
    userId: string | null;
    saving: boolean;
    onChange: (config: BotConfig) => void;
    onSave: () => void;
}

export default function BotConfigForm({ botConfig, userId, saving, onChange, onSave }: BotConfigFormProps) {
    const [webhookUrl, setWebhookUrl] = useState("");
    const [connectingWebhook, setConnectingWebhook] = useState(false);

    // Strip userId suffix from secret for display
    let zaloSecretInput = botConfig.zalo?.webhook_secret || "";
    if (userId && zaloSecretInput.endsWith(`_${userId}`)) {
        zaloSecretInput = zaloSecretInput.slice(0, -userId.length - 1); // Remove _userId
    }

    // Generate preview of final secret with userId suffix
    const baseSecret = zaloSecretInput.trim() || "auto";
    const finalSecret = userId ? `${baseSecret}_${userId}` : `${baseSecret}_<your-user-id>`;

    const handleConnectWebhook = async () => {
        if (!webhookUrl) {
            toast.error("Please enter webhook URL");
            return;
        }

        try {
            setConnectingWebhook(true);
            await botConfigService.setZaloWebhook(webhookUrl);
            toast.success("Zalo webhook connected successfully!");
        } catch (err: any) {
            console.error("Error connecting webhook:", err);
            toast.error(err.response?.data?.message || "Failed to connect webhook");
        } finally {
            setConnectingWebhook(false);
        }
    };

    return (
        <Card>
            <CardHeader>
                <CardTitle>Bot Configuration</CardTitle>
                <CardDescription>
                    Configure your Telegram and Zalo bot tokens for sending reminders
                </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
                <div className="space-y-2">
                    <Label htmlFor="telegram-token">Telegram Bot Token</Label>
                    <Input
                        id="telegram-token"
                        type="password"
                        placeholder="Enter your Telegram bot token"
                        value={botConfig.telegram?.bot_token || ""}
                        onChange={(e) => onChange({
                            ...botConfig,
                            telegram: { ...botConfig.telegram, bot_token: e.target.value }
                        })}
                    />
                    <p className="text-sm text-muted-foreground">
                        Get your token from @BotFather on Telegram
                    </p>
                </div>

                <div className="space-y-2">
                    <Label htmlFor="zalo-token">Zalo Bot Token</Label>
                    <Input
                        id="zalo-token"
                        type="password"
                        placeholder="Enter your Zalo bot token"
                        value={botConfig.zalo?.bot_token || ""}
                        onChange={(e) => onChange({
                            ...botConfig,
                            zalo: { ...botConfig.zalo, bot_token: e.target.value }
                        })}
                    />
                    <p className="text-sm text-muted-foreground">
                        Get your token from Zalo Developer Console
                    </p>
                </div>

                <div className="space-y-2">
                    <Label htmlFor="zalo-secret">Zalo Webhook Secret (Optional)</Label>
                    <Input
                        id="zalo-secret"
                        type="text"
                        placeholder="Enter your Zalo webhook secret (optional)"
                        value={zaloSecretInput}
                        onChange={(e) => onChange({
                            ...botConfig,
                            zalo: { ...botConfig.zalo, webhook_secret: e.target.value }
                        })}
                    />
                    <div className="bg-blue-50 dark:bg-blue-950 border border-blue-200 dark:border-blue-800 rounded p-2">
                        <p className="text-xs text-blue-700 dark:text-blue-300">
                            <strong>Final secret (with auto-suffix):</strong> <code className="bg-blue-100 dark:bg-blue-900 px-1 rounded">{finalSecret}</code>
                        </p>
                        <p className="text-xs text-blue-600 dark:text-blue-400 mt-1">
                            Your user ID will be automatically appended to ensure uniqueness
                        </p>
                    </div>
                    <p className="text-sm text-muted-foreground">
                        Used to verify webhook requests from Zalo
                    </p>
                </div>

                <Button onClick={onSave} disabled={saving} className="w-full">
                    {saving ? "Saving..." : "Save Configuration"}
                </Button>

                {/* <div className="border-t pt-4 mt-4">
                    <h3 className="font-semibold mb-2">Connect Zalo Webhook</h3>
                    <p className="text-sm text-muted-foreground mb-3">
                        After saving your config, connect your webhook URL (e.g., ngrok URL for development or your domain for production)
                    </p>
                    <div className="space-y-2">
                        <Label htmlFor="webhook-url">Webhook URL</Label>
                        <div className="flex gap-2">
                            <Input
                                id="webhook-url"
                                type="url"
                                placeholder="https://your-domain.com/api/webhooks/zalo"
                                value={webhookUrl}
                                onChange={(e) => setWebhookUrl(e.target.value)}
                            />
                            <Button
                                onClick={handleConnectWebhook}
                                disabled={connectingWebhook || !webhookUrl}
                                className="gap-2"
                            >
                                {connectingWebhook ? (
                                    <>
                                        <Loader2 className="h-4 w-4 animate-spin" />
                                        Connecting...
                                    </>
                                ) : (
                                    <>
                                        <LinkIcon className="h-4 w-4" />
                                        Connect
                                    </>
                                )}
                            </Button>
                        </div>
                        <p className="text-xs text-muted-foreground">
                            Development: Use ngrok URL (e.g., <code className="bg-muted px-1 rounded">https://abc123.ngrok-free.app/api/webhooks/zalo</code>)<br />
                            Production: Use my domain (e.g., <code className="bg-muted px-1 rounded">https://datn.tedux.vn/api/webhooks/zalo</code>)
                        </p>
                    </div>
                </div> */}
            </CardContent>
        </Card>
    );
}
