import { useState } from "react";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Button } from "@/components/ui/button";
import { Plus, Loader2 } from "lucide-react";
import { toast } from "sonner";
import { employeeService, Employee } from "@/services/employee.service";
import { botConfigService, BotConfig } from "@/services/botConfig.service";
import { useEffect } from "react";

interface EmployeeFormProps {
    botConfig: BotConfig;
    initialData?: Employee | null;
    onEmployeeCreated: () => void;
    onCancelEdit?: () => void;
}

export default function EmployeeForm({ botConfig, initialData, onEmployeeCreated, onCancelEdit }: EmployeeFormProps) {
    const [newEmployeeName, setNewEmployeeName] = useState("");
    const [newEmployeePlatform, setNewEmployeePlatform] = useState("");
    const [newEmployeeUid, setNewEmployeeUid] = useState("");
    const [newEmployeeDob, setNewEmployeeDob] = useState("");

    useEffect(() => {
        if (initialData) {
            setNewEmployeeName(initialData.name);
            setNewEmployeePlatform(initialData.platform.toString());
            setNewEmployeeUid(initialData.uid_platform);
            setNewEmployeeDob(initialData.date_of_birth ? new Date(initialData.date_of_birth).toISOString().split('T')[0] : "");
        } else {
            setNewEmployeeName("");
            setNewEmployeePlatform("");
            setNewEmployeeUid("");
            setNewEmployeeDob("");
        }
    }, [initialData]);

    const [showUpdatesDialog, setShowUpdatesDialog] = useState(false);
    const [platformUpdates, setPlatformUpdates] = useState<any>(null);
    const [loadingUpdates, setLoadingUpdates] = useState(false);
    const [countdown, setCountdown] = useState(0);
    const [pollingInterval, setPollingInterval] = useState<NodeJS.Timeout | null>(null);

    const handleGetUpdates = async (platform: 'telegram' | 'zalo') => {
        try {
            setLoadingUpdates(true);
            setCountdown(10);
            setPlatformUpdates(null);

            if (pollingInterval) {
                clearInterval(pollingInterval);
            }

            let timeLeft = 10;

            const interval = setInterval(async () => {
                timeLeft -= 1;
                setCountdown(timeLeft);

                if (timeLeft % 4 === 0) {
                    try {
                        const updates = await botConfigService.getPlatformUpdates(platform);

                        if (updates?.result && updates.result.length > 0) {
                            setPlatformUpdates(updates);
                            setShowUpdatesDialog(true);
                            setLoadingUpdates(false);
                            setCountdown(0);
                            clearInterval(interval);
                            setPollingInterval(null);
                            toast.success("Updates received!");
                            return;
                        }
                    } catch (err) {
                        console.error("Polling error:", err);
                    }
                }

                if (timeLeft <= 0) {
                    clearInterval(interval);
                    setPollingInterval(null);
                    setLoadingUpdates(false);
                    setCountdown(0);

                    if (!platformUpdates || !platformUpdates.result || platformUpdates.result.length === 0) {
                        toast.info("No new messages received. Please try sending a message to your bot.");
                    }
                }
            }, 1000);

            setPollingInterval(interval);

        } catch (err: any) {
            console.error("Error getting updates:", err);
            toast.error(err.response?.data?.message || "Failed to get updates");
            setLoadingUpdates(false);
            setCountdown(0);
            if (pollingInterval) {
                clearInterval(pollingInterval);
                setPollingInterval(null);
            }
        }
    };

    const handleSaveEmployee = async () => {
        if (!newEmployeeName || !newEmployeePlatform || !newEmployeeUid) {
            toast.error("Vui lòng điền đầy đủ thông tin bắt buộc");
            return;
        }

        try {
            const data = {
                name: newEmployeeName,
                platform: parseInt(newEmployeePlatform),
                uid_platform: newEmployeeUid,
                ...(newEmployeeDob && { date_of_birth: newEmployeeDob }),
            };

            if (initialData) {
                await employeeService.updateEmployee(initialData.id, data);
                toast.success("Cập nhật employee thành công");
            } else {
                await employeeService.createEmployee(data);
                toast.success("Tạo employee thành công");
            }

            setNewEmployeeName("");
            setNewEmployeePlatform("");
            setNewEmployeeUid("");
            setNewEmployeeDob("");

            onEmployeeCreated();
        } catch (err: any) {
            console.error("Error saving employee:", err);
            toast.error(err.response?.data?.message || "Không thể lưu employee");
        }
    };

    return (
        <>
            <Card>
                <CardHeader>
                    <CardTitle>{initialData ? "Edit Employee" : "Add New Employee"}</CardTitle>
                    <CardDescription>{initialData ? "Cập nhật thông tin nhân viên" : "Thêm nhân viên mới vào hệ thống"}</CardDescription>
                </CardHeader>
                <CardContent className="space-y-4">
                    <div className="grid gap-4 md:grid-cols-2">
                        <div className="space-y-2">
                            <Label htmlFor="emp-name">Name <span className="text-destructive">*</span></Label>
                            <Input
                                id="emp-name"
                                placeholder="Employee name"
                                value={newEmployeeName}
                                onChange={(e) => setNewEmployeeName(e.target.value)}
                            />
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="emp-dob">Date of Birth</Label>
                            <Input
                                id="emp-dob"
                                type="date"
                                value={newEmployeeDob}
                                onChange={(e) => setNewEmployeeDob(e.target.value)}
                            />
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="platform">Platform <span className="text-destructive">*</span></Label>
                            <Select value={newEmployeePlatform} onValueChange={setNewEmployeePlatform}>
                                <SelectTrigger id="platform">
                                    <SelectValue placeholder="Select platform" />
                                </SelectTrigger>
                                <SelectContent>
                                    <SelectItem value="1">Telegram</SelectItem>
                                    <SelectItem value="2">Zalo</SelectItem>
                                </SelectContent>
                            </Select>
                        </div>
                        <div className="space-y-2">
                            <Label htmlFor="uid">Platform UID <span className="text-destructive">*</span></Label>
                            <Input
                                id="uid"
                                placeholder="User ID on platform"
                                value={newEmployeeUid}
                                onChange={(e) => setNewEmployeeUid(e.target.value)}
                            />
                            <div className="text-xs text-muted-foreground space-y-1">
                                <p className="font-medium">How to get UID?</p>
                                {newEmployeePlatform === "1" && (
                                    <div className="space-y-1">
                                        <p className="font-semibold text-foreground">⚠️ Important Steps:</p>
                                        <p>1. Click the button below</p>
                                        <p>2. <strong>Send a message</strong> to your bot on Telegram</p>
                                        <Button
                                            variant="outline"
                                            size="sm"
                                            onClick={() => handleGetUpdates('telegram')}
                                            disabled={loadingUpdates}
                                            className="w-full"
                                        >
                                            {loadingUpdates ? (
                                                <>
                                                    <Loader2 className="h-3 w-3 animate-spin mr-2" />
                                                    Waiting for message...
                                                </>
                                            ) : (
                                                'Get Recent Messages'
                                            )}
                                        </Button>
                                        {countdown > 0 && (
                                            <div className="bg-blue-50 dark:bg-blue-950 border border-blue-200 dark:border-blue-800 rounded p-2 text-center">
                                                <p className="text-blue-700 dark:text-blue-300 font-semibold">
                                                    ⏱️ Send a message now! Time left: {countdown}s
                                                </p>
                                            </div>
                                        )}
                                        <p className="text-xs">3. The dialog will appear automatically when your message is received</p>
                                        <p className="text-xs">4. Look for <code className="bg-muted px-1 rounded">id</code> inside <code className="bg-muted px-1 rounded">chat</code> object</p>
                                    </div>
                                )}
                                {newEmployeePlatform === "2" && (
                                    <div className="space-y-1">
                                        <p className="font-semibold text-foreground">⚠️ Important Steps:</p>
                                        <p>1. Click the button below</p>
                                        <p>2. <strong>Send a message</strong> to your bot on Zalo</p>
                                        <Button
                                            variant="outline"
                                            size="sm"
                                            onClick={() => handleGetUpdates('zalo')}
                                            disabled={loadingUpdates}
                                            className="w-full"
                                        >
                                            {loadingUpdates ? (
                                                <>
                                                    <Loader2 className="h-3 w-3 animate-spin mr-2" />
                                                    Waiting for message...
                                                </>
                                            ) : (
                                                'Get Recent Messages'
                                            )}
                                        </Button>
                                        {countdown > 0 && (
                                            <div className="bg-blue-50 dark:bg-blue-950 border border-blue-200 dark:border-blue-800 rounded p-2 text-center">
                                                <p className="text-blue-700 dark:text-blue-300 font-semibold">
                                                    ⏱️ Send a message now! Time left: {countdown}s
                                                </p>
                                            </div>
                                        )}
                                        <p className="text-xs">3. The dialog will appear automatically when your message is received</p>
                                    </div>
                                )}
                                {!newEmployeePlatform && (
                                    <p>Select a platform to see instructions</p>
                                )}
                            </div>
                        </div>
                    </div>
                    <div className="flex gap-2">
                        <Button
                            onClick={handleSaveEmployee}
                            disabled={!newEmployeeName || !newEmployeePlatform || !newEmployeeUid}
                        >
                            <Plus className="h-4 w-4 mr-2" />
                            {initialData ? "Update Employee" : "Save Employee"}
                        </Button>
                        {initialData && onCancelEdit && (
                            <Button variant="outline" onClick={onCancelEdit}>
                                Cancel
                            </Button>
                        )}
                    </div>
                </CardContent>
            </Card>

            {showUpdatesDialog && (
                <div className="fixed inset-0 bg-black/50 flex items-center justify-center z-50">
                    <div className="bg-background rounded-lg p-6 max-w-3xl max-h-[80vh] overflow-y-auto">
                        <h2 className="text-xl font-bold mb-4">Recent Updates</h2>

                        {/* Show sender UIDs prominently for easy copying */}
                        {platformUpdates?.result && platformUpdates.result.length > 0 && (
                            <div className="mb-4 space-y-2">
                                <p className="font-semibold text-sm">📋 Sender UIDs (copy one of these):</p>
                                {platformUpdates.result.map((update: any, idx: number) => {
                                    const senderId = update.message?.from?.id || update.message?.chat?.id;
                                    if (senderId) {
                                        return (
                                            <div key={idx} className="bg-green-50 dark:bg-green-950 border border-green-200 dark:border-green-800 rounded p-2">
                                                <code className="text-green-700 dark:text-green-300 font-mono text-sm font-bold">
                                                    {senderId}
                                                </code>
                                                <p className="text-xs text-green-600 dark:text-green-400 mt-1">
                                                    Message: "{update.message?.text}"
                                                </p>
                                            </div>
                                        );
                                    }
                                    return null;
                                })}
                            </div>
                        )}

                        <details className="mb-4">
                            <summary className="cursor-pointer text-sm text-muted-foreground">
                                Show full JSON response
                            </summary>
                            <pre className="bg-muted p-4 rounded-lg overflow-x-auto text-xs mt-2">
                                {JSON.stringify(platformUpdates, null, 2)}
                            </pre>
                        </details>

                        <Button onClick={() => setShowUpdatesDialog(false)}>Close</Button>
                    </div>
                </div>
            )}
        </>
    );
}
