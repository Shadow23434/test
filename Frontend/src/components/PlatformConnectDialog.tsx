import { useState, useEffect } from "react";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";
import { Button } from "@/components/ui/button";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Label } from "@/components/ui/label";
import { Input } from "@/components/ui/input";
import { Badge } from "@/components/ui/badge";
import { Progress } from "@/components/ui/progress";
import { Link, RefreshCw, CheckCircle2, XCircle } from "lucide-react";
import { toast } from "sonner";
import axiosInstance from "@/lib/axios";

interface PlatformConnectDialogProps {
  open: boolean;
  onOpenChange: (open: boolean) => void;
  onSyncComplete?: (tasks: any[]) => void;
}

interface ConnectionStatus {
  connected: boolean;
  platform: string;
  workspace?: {
    id: string;
    name: string;
  };
}

const PlatformConnectDialog = ({ open, onOpenChange, onSyncComplete }: PlatformConnectDialogProps) => {
  const [selectedPlatform, setSelectedPlatform] = useState<string>("clickup");
  const [connectionStatus, setConnectionStatus] = useState<ConnectionStatus | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [isSyncing, setIsSyncing] = useState(false);
  const [syncProgress, setSyncProgress] = useState(0);
  const [syncStatus, setSyncStatus] = useState<string>("");
  const [clientId, setClientId] = useState("");
  const [clientSecret, setClientSecret] = useState("");
  const [abortController, setAbortController] = useState<AbortController | null>(null);

  // Kiểm tra trạng thái kết nối khi mở dialog
  useEffect(() => {
    if (open && selectedPlatform) {
      checkConnectionStatus();
    }
  }, [open, selectedPlatform]);

  // Cleanup khi component unmount hoặc dialog đóng
  useEffect(() => {
    return () => {
      if (abortController) {
        abortController.abort();
      }
    };
  }, [abortController]);

  const checkConnectionStatus = async () => {
    try {
      const response = await axiosInstance.get("/platform/status", {
        params: { platform: selectedPlatform },
      });

      setConnectionStatus(response.data);
    } catch (error: any) {
      console.error("Error checking connection status:", error);
      setConnectionStatus({ connected: false, platform: selectedPlatform });
    }
  };

  const handleConnect = async () => {
    try {
      setIsLoading(true);

      if (!clientId || !clientSecret) {
        toast.error("Vui lòng nhập Client ID và Client Secret");
        return;
      }

      // Gọi API để lấy OAuth URL
      const response = await axiosInstance.post(
        "/platform/connect",
        { 
          platform: selectedPlatform,
          clientId,
          clientSecret
        }
      );

      const { authUrl } = response.data;

      // Mở popup OAuth
      const width = 600;
      const height = 700;
      const left = window.screen.width / 2 - width / 2;
      const top = window.screen.height / 2 - height / 2;

      const popup = window.open(
        authUrl,
        "OAuth Login",
        `width=${width},height=${height},left=${left},top=${top}`
      );

      // Lắng nghe message từ popup hoặc kiểm tra URL redirect
      const checkPopup = setInterval(() => {
        if (!popup || popup.closed) {
          clearInterval(checkPopup);
          // Kiểm tra lại trạng thái kết nối
          setTimeout(() => {
            checkConnectionStatus();
            // Clear credentials sau khi kết nối
            setClientId("");
            setClientSecret("");
          }, 1000);
        }
      }, 500);
    } catch (error: any) {
      console.error("Error connecting:", error);
      toast.error(error.response?.data?.message || "Lỗi khi kết nối platform");
    } finally {
      setIsLoading(false);
    }
  };

  const handleSync = async () => {
    // Tạo AbortController để có thể cancel request
    const controller = new AbortController();
    setAbortController(controller);

    try {
      setIsSyncing(true);
      setSyncProgress(0);
      setSyncStatus("Đang kết nối với ClickUp...");

      // Simulate progress steps
      const progressTimer1 = setTimeout(() => {
        if (!controller.signal.aborted) {
          setSyncProgress(20);
          setSyncStatus("Đang lấy danh sách tasks từ ClickUp...");
        }
      }, 300);

      const progressTimer2 = setTimeout(() => {
        if (!controller.signal.aborted) {
          setSyncProgress(50);
          setSyncStatus("Đang xử lý và lưu tasks...");
        }
      }, 800);

      const response = await axiosInstance.post(
        "/platform/sync",
        { platform: selectedPlatform },
        { signal: controller.signal }
      );

      // Clear timers nếu request thành công
      clearTimeout(progressTimer1);
      clearTimeout(progressTimer2);

      if (controller.signal.aborted) return;

      setSyncProgress(80);
      setSyncStatus("Đang hoàn tất...");

      const { synced, tasks, errors } = response.data;
      
      setSyncProgress(100);
      setSyncStatus(`Hoàn thành! Đã đồng bộ ${synced} tasks${errors > 0 ? ` (${errors} lỗi)` : ""}`);

      setTimeout(() => {
        if (controller.signal.aborted) return;

        toast.success(`Đã đồng bộ ${synced} tasks thành công!`);

        // Callback để cập nhật danh sách tasks
        if (onSyncComplete && tasks) {
          onSyncComplete(tasks);
        }

        // Reset và đóng dialog sau khi sync thành công
        setIsSyncing(false);
        setSyncProgress(0);
        setSyncStatus("");
        setAbortController(null);
        onOpenChange(false);
      }, 500);
    } catch (error: any) {
      // Không hiển thị error nếu user đã cancel
      if (error.name === "CanceledError" || error.code === "ERR_CANCELED") {
        setIsSyncing(false);
        setSyncProgress(0);
        setSyncStatus("");
        setAbortController(null);
        return;
      }

      console.error("Error syncing tasks:", error);
      setSyncProgress(0);
      setSyncStatus("");
      setIsSyncing(false);
      setAbortController(null);
      toast.error(error.response?.data?.message || "Lỗi khi đồng bộ tasks");
    }
  };

  const handleCancelSync = () => {
    if (abortController) {
      abortController.abort();
    }
    setIsSyncing(false);
    setSyncProgress(0);
    setSyncStatus("");
    setAbortController(null);
    toast.info("Đã hủy đồng bộ");
  };

  const handleDisconnect = async () => {
    try {
      await axiosInstance.post(
        "/platform/unlink",
        { platform: selectedPlatform }
      );

      toast.success("Đã hủy kết nối thành công");
      setConnectionStatus({ connected: false, platform: selectedPlatform });
    } catch (error: any) {
      console.error("Error disconnecting:", error);
      toast.error(error.response?.data?.message || "Lỗi khi hủy kết nối");
    }
  };

  return (
    <Dialog open={open} onOpenChange={onOpenChange}>
      <DialogContent className="sm:max-w-[500px]">
        <DialogHeader>
          <DialogTitle className="flex items-center gap-2">
            <Link className="h-5 w-5" />
            Kết nối Platform
          </DialogTitle>
          <DialogDescription>
            Kết nối với các nền tảng quản lý công việc để đồng bộ tasks
          </DialogDescription>
        </DialogHeader>

        <div className="space-y-6 py-4">
          {/* Platform Selection */}
          <div className="space-y-2">
            <Label htmlFor="platform">Chọn nền tảng</Label>
            <Select value={selectedPlatform} onValueChange={setSelectedPlatform}>
              <SelectTrigger id="platform">
                <SelectValue placeholder="Chọn platform" />
              </SelectTrigger>
              <SelectContent>
                <SelectItem value="clickup">ClickUp</SelectItem>
                <SelectItem value="jira" disabled>
                  Jira (Coming soon)
                </SelectItem>
                <SelectItem value="trello" disabled>
                  Trello (Coming soon)
                </SelectItem>
                <SelectItem value="asana" disabled>
                  Asana (Coming soon)
                </SelectItem>
              </SelectContent>
            </Select>
          </div>

          {/* Client Credentials - Chỉ hiển thị khi chưa kết nối */}
          {!connectionStatus?.connected && (
            <div className="space-y-4 rounded-lg border p-4 bg-muted/50">
              <div className="space-y-2">
                <Label htmlFor="clientId">Client ID</Label>
                <Input
                  id="clientId"
                  type="text"
                  placeholder="Nhập ClickUp Client ID"
                  value={clientId}
                  onChange={(e) => setClientId(e.target.value)}
                />
              </div>
              <div className="space-y-2">
                <Label htmlFor="clientSecret">Client Secret</Label>
                <Input
                  id="clientSecret"
                  type="password"
                  placeholder="Nhập ClickUp Client Secret"
                  value={clientSecret}
                  onChange={(e) => setClientSecret(e.target.value)}
                />
              </div>
              <p className="text-xs text-muted-foreground">
                💡 Lấy Client ID và Secret từ{" "}
                <a
                  href="https://app.clickup.com/settings/apps"
                  target="_blank"
                  rel="noopener noreferrer"
                  className="text-primary hover:underline"
                >
                  ClickUp Settings
                </a>
              </p>
            </div>
          )}

          {/* Connection Status */}
          {connectionStatus && (
            <div className="rounded-lg border p-4 space-y-3">
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium">Trạng thái</span>
                {connectionStatus.connected ? (
                  <Badge className="gap-1" variant="default">
                    <CheckCircle2 className="h-3 w-3" />
                    Đã kết nối
                  </Badge>
                ) : (
                  <Badge className="gap-1" variant="secondary">
                    <XCircle className="h-3 w-3" />
                    Chưa kết nối
                  </Badge>
                )}
              </div>

              {connectionStatus.connected && connectionStatus.workspace && (
                <div className="space-y-1">
                  <span className="text-sm text-muted-foreground">Workspace:</span>
                  <p className="text-sm font-medium">{connectionStatus.workspace.name}</p>
                </div>
              )}
            </div>
          )}

          {/* Sync Progress - Chỉ hiển thị khi đang sync */}
          {isSyncing && (
            <div className="space-y-3 rounded-lg border p-4 bg-muted/50">
              <div className="flex items-center justify-between">
                <span className="text-sm font-medium">Đang đồng bộ tasks</span>
                <span className="text-xs text-muted-foreground">{syncProgress}%</span>
              </div>
              <Progress value={syncProgress} className="h-2" />
              {syncStatus && (
                <p className="text-xs text-muted-foreground animate-pulse">
                  {syncStatus}
                </p>
              )}
            </div>
          )}
        </div>

        <DialogFooter className="gap-2">
          {connectionStatus?.connected ? (
            <>
              <Button
                variant="outline"
                onClick={handleDisconnect}
                className="gap-2"
              >
                <XCircle className="h-4 w-4" />
                Ngắt kết nối
              </Button>
              <Button
                onClick={handleSync}
                disabled={isSyncing}
                className="gap-2"
              >
                <RefreshCw className={`h-4 w-4 ${isSyncing ? "animate-spin" : ""}`} />
                {isSyncing ? "Đang đồng bộ..." : "Đồng bộ Tasks"}
              </Button>
              {isSyncing && (
                <Button
                  variant="outline"
                  onClick={handleCancelSync}
                  className="gap-2"
                >
                  Hủy
                </Button>
              )}
            </>
          ) : (
            <Button
              onClick={handleConnect}
              disabled={isLoading || !selectedPlatform || !clientId || !clientSecret}
              className="gap-2 w-full"
            >
              <Link className="h-4 w-4" />
              {isLoading ? "Đang kết nối..." : "Kết nối ngay"}
            </Button>
          )}
        </DialogFooter>
      </DialogContent>
    </Dialog>
  );
};

export default PlatformConnectDialog;

