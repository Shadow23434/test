import { useEffect, useState } from "react";
import Navbar from "@/components/Navbar";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Separator } from "@/components/ui/separator";
import { toast } from "sonner";
import { useQuery } from "@tanstack/react-query";
import { authService } from "@/services/auth.service";
import { useAuth } from "@/hooks/useAuth";
import { useNavigate } from "react-router-dom";
import {
  Dialog,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
} from "@/components/ui/dialog";

const Profile = () => {
  const [profileData, setProfileData] = useState({
    name: "",
    email: "",
    phone: "",
    dateOfBirth: "",
  });

  const {
    data: profile,
    isLoading,
    isError,
  } = useQuery({
    queryKey: ["profile"],
    queryFn: authService.getProfile,
  });

  useEffect(() => {
    if (profile) {
      setProfileData({
        name: profile.fullName || "",
        email: profile.gmail || "",
        phone: profile.phone || "",
        dateOfBirth: profile.date ? String(profile.date).slice(0, 10) : "",
      });
    }
  }, [profile]);

  const [passwordData, setPasswordData] = useState({
    currentPassword: "",
    newPassword: "",
    confirmPassword: "",
  });

  const [oauthClient, setOauthClient] = useState({
    client_id: "",
    client_secret: "",
  });
  const [newEmail, setNewEmail] = useState("");
  const [oauthVerified, setOauthVerified] = useState<boolean>(false);
  const [editingOAuth, setEditingOAuth] = useState<boolean>(false);
  const [showVerifyPrompt, setShowVerifyPrompt] = useState<boolean>(false);
  const { logout } = useAuth();
  const navigate = useNavigate();

  // 🔎 Load trạng thái Google OAuth từ server
  const { data: googleStatus, refetch: refetchGoogleStatus } = useQuery({
    queryKey: ["google-status"],
    queryFn: authService.getGoogleStatus,
  });

  useEffect(() => {
    if (googleStatus?.verified) {
      setOauthVerified(true);
    } else {
      setOauthVerified(false);
      setEditingOAuth(false);
    }
  }, [googleStatus]);

  const handleUpdateProfile = (e: React.FormEvent) => {
    e.preventDefault();
    toast.success("Profile updated successfully!");
  };

  const handleChangePassword = async (e: React.FormEvent) => {
    e.preventDefault();

    if (
      !passwordData.currentPassword ||
      !passwordData.newPassword ||
      !passwordData.confirmPassword
    ) {
      toast.error("Please fill in all password fields");
      return;
    }

    if (passwordData.newPassword !== passwordData.confirmPassword) {
      toast.error("New passwords do not match");
      return;
    }

    try {
      await authService.changePassword({
        oldPassword: passwordData.currentPassword,
        newPassword: passwordData.newPassword,
        confirmPassword: passwordData.confirmPassword,
      });
      toast.success("Password changed successfully. Please log in again.");
      setPasswordData({
        currentPassword: "",
        newPassword: "",
        confirmPassword: "",
      });
      await logout();
    } catch (err: any) {
      toast.error(err?.response?.data?.message || "Failed to change password");
    }
  };

  const handleVerifyOAuth2 = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!oauthClient.client_id || !oauthClient.client_secret) {
      toast.error("Please enter Client ID and Client Secret");
      return;
    }

    // Lưu trạng thái hiện tại để so sánh sau verify
    const prevMasked = googleStatus?.clientIdMasked || null;
    const prevUpdatedAt = googleStatus?.updatedAt || null;

    try {
      const res = await authService.verifyOAuth2({
        client_id: oauthClient.client_id,
        client_secret: oauthClient.client_secret,
      });
      // Mở tab xác thực Google
      window.open(res.url, "_blank");
      toast.success(
        "Mở Google OAuth2. Hoàn tất xác minh rồi quay lại đây."
      );

      // Poll kiểm tra cập nhật (tối đa ~10s)
      let attempts = 0;
      const maxAttempts = 5;
      const interval = setInterval(async () => {
        attempts += 1;
        const latest = await refetchGoogleStatus();
        const data = latest.data;
        const changed = !!(
          data &&
          ((data.updatedAt && data.updatedAt !== prevUpdatedAt) ||
            (data.clientIdMasked && data.clientIdMasked !== prevMasked))
        );
        if (changed) {
          clearInterval(interval);
          setEditingOAuth(false);
          setOauthClient({ client_id: "", client_secret: "" });
          toast.success("Thông tin xác thực OAuth2 đã được cập nhật thành công.");
          navigate("/dashboard");
          window.location.href = 'http://localhost:8080/dashboard';
        } else if (attempts >= maxAttempts) {
          clearInterval(interval);
          // Không thay đổi gì nếu không thành công
          setEditingOAuth(false);
          toast.info("Không có thay đổi. Giữ lại thông tin xác thực OAuth2 cũ.");
        }
      }, 2000);
    } catch (err: any) {
      // Thất bại: giữ nguyên trạng thái cũ
      setEditingOAuth(false);
      toast.error(
        err?.response?.data?.message || "Failed to start OAuth2 verification"
      );
    }
  };

  useEffect(() => {
    if (sessionStorage.getItem("oauthVerified") === "true") {
      setOauthVerified(true);
    }
  }, []);

  const handleUpdateEmail = async (e: React.FormEvent) => {
    e.preventDefault();
    if (!newEmail) {
      toast.error("Please enter a new email");
      return;
    }
    if (!oauthVerified) {
      toast.error("Please verify OAuth2 before updating email");
      return;
    }
    try {
      await authService.updateEmail(newEmail);
      toast.success(
        "Email update request submitted. You can verify now or later."
      );
      setNewEmail("");
      setShowVerifyPrompt(true);
    } catch (err: any) {
      toast.error(err?.response?.data?.message || "Failed to update email");
    }
  };

  const handleVerifyNow = async () => {
    if (!oauthClient.client_id || !oauthClient.client_secret) {
      toast.error("Please enter Client ID and Client Secret");
      return;
    }
    try {
      const res = await authService.verifyOAuth2({
        client_id: oauthClient.client_id,
        client_secret: oauthClient.client_secret,
      });
      window.open(res.url, "_blank");
      setTimeout(() => refetchGoogleStatus(), 2000);
      toast.success("Opened Google OAuth2 for verification.");
    } catch (err: any) {
      toast.error(
        err?.response?.data?.message || "Failed to start OAuth2 verification"
      );
    }
  };

  const oauthInputsDisabled = oauthVerified && !editingOAuth;

  return (
    <div className="min-h-screen bg-background">
      <Navbar />

      <main className="container mx-auto px-4 py-8 max-w-2xl">
        <div className="mb-8">
          <h1 className="text-3xl font-bold mb-2">Profile Settings</h1>
          <p className="text-muted-foreground">
            Manage your account information
          </p>
        </div>

        <div className="space-y-6">
          <Card>
            <CardHeader>
              <CardTitle>Personal Information</CardTitle>
              <CardDescription>Update your personal details</CardDescription>
            </CardHeader>
            <CardContent>
              <form onSubmit={handleUpdateProfile} className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="name">Full Name</Label>
                  <Input
                    id="name"
                    value={profileData.name}
                    onChange={(e) =>
                      setProfileData({ ...profileData, name: e.target.value })
                    }
                  />
                </div>

                <div className="space-y-2">
                  <Label htmlFor="email">Email</Label>
                  <Input
                    id="email"
                    type="email"
                    value={profileData.email}
                    disabled
                    className="bg-muted"
                  />
                  <p className="text-xs text-muted-foreground">
                    Email cannot be changed
                  </p>
                </div>

                <div className="space-y-2">
                  <Label htmlFor="phone">Phone Number</Label>
                  <Input
                    id="phone"
                    type="tel"
                    value={profileData.phone}
                    onChange={(e) =>
                      setProfileData({ ...profileData, phone: e.target.value })
                    }
                  />
                </div>

                <div className="space-y-2">
                  <Label htmlFor="dob">Date of Birth</Label>
                  <Input
                    id="dob"
                    type="date"
                    value={profileData.dateOfBirth}
                    onChange={(e) =>
                      setProfileData({
                        ...profileData,
                        dateOfBirth: e.target.value,
                      })
                    }
                  />
                </div>

                <Button type="submit" className="w-full" disabled={isLoading}>
                  {isLoading ? "Loading..." : "Update Profile"}
                </Button>
              </form>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Verify OAuth2</CardTitle>
              <CardDescription>
                Verify Google OAuth2 before sensitive actions like updating
                email
              </CardDescription>
            </CardHeader>
            <CardContent>
              <form onSubmit={handleVerifyOAuth2} className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="client-id">Client ID</Label>
                  <Input
                    id="client-id"
                    type="text"
                    placeholder={
                      googleStatus?.clientIdMasked ||
                      "Enter your Google OAuth Client ID"
                    }
                    value={oauthClient.client_id}
                    onChange={(e) =>
                      setOauthClient({
                        ...oauthClient,
                        client_id: e.target.value,
                      })
                    }
                    disabled={oauthInputsDisabled}
                    className={oauthInputsDisabled ? "bg-muted" : undefined}
                  />
                </div>

                <div className="space-y-2">
                  <Label htmlFor="client-secret">Client Secret</Label>
                  <Input
                    id="client-secret"
                    type="password"
                    placeholder={
                      oauthInputsDisabled
                        ? "Hidden (click Change to edit)"
                        : "Enter your Google OAuth Client Secret"
                    }
                    value={oauthClient.client_secret}
                    onChange={(e) =>
                      setOauthClient({
                        ...oauthClient,
                        client_secret: e.target.value,
                      })
                    }
                    disabled={oauthInputsDisabled}
                    className={oauthInputsDisabled ? "bg-muted" : undefined}
                  />
                </div>

                {!oauthInputsDisabled ? (
                  <Button type="submit" className="w-full">
                    {editingOAuth ? "Confirm & Verify" : "Start Verification"}
                  </Button>
                ) : (
                  <div className="space-y-2">
                    <p className="text-xs text-green-600">
                      OAuth2 verified. Fields are locked.
                    </p>
                    <Button
                      type="button"
                      variant="secondary"
                      className="w-full"
                      onClick={() => setEditingOAuth(true)}
                    >
                      Change OAuth2 credentials
                    </Button>
                  </div>
                )}
              </form>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Update Email</CardTitle>
              <CardDescription>
                Requires OAuth2 verification first
              </CardDescription>
            </CardHeader>
            <CardContent>
              <form onSubmit={handleUpdateEmail} className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="new-email">New Email</Label>
                  <Input
                    id="new-email"
                    type="email"
                    placeholder="Enter new email"
                    value={newEmail}
                    onChange={(e) => setNewEmail(e.target.value)}
                  />
                </div>
                <Button
                  type="submit"
                  className="w-full"
                  disabled={!oauthVerified}
                >
                  Update Email
                </Button>
              </form>
            </CardContent>
          </Card>

          <Card>
            <CardHeader>
              <CardTitle>Change Password</CardTitle>
              <CardDescription>
                Update your password to keep your account secure
              </CardDescription>
            </CardHeader>
            <CardContent>
              <form onSubmit={handleChangePassword} className="space-y-4">
                <div className="space-y-2">
                  <Label htmlFor="current-password">Current Password</Label>
                  <Input
                    id="current-password"
                    type="password"
                    value={passwordData.currentPassword}
                    onChange={(e) =>
                      setPasswordData({
                        ...passwordData,
                        currentPassword: e.target.value,
                      })
                    }
                  />
                </div>

                <Separator />

                <div className="space-y-2">
                  <Label htmlFor="new-password">New Password</Label>
                  <Input
                    id="new-password"
                    type="password"
                    value={passwordData.newPassword}
                    onChange={(e) =>
                      setPasswordData({
                        ...passwordData,
                        newPassword: e.target.value,
                      })
                    }
                  />
                </div>

                <div className="space-y-2">
                  <Label htmlFor="confirm-password">Confirm New Password</Label>
                  <Input
                    id="confirm-password"
                    type="password"
                    value={passwordData.confirmPassword}
                    onChange={(e) =>
                      setPasswordData({
                        ...passwordData,
                        confirmPassword: e.target.value,
                      })
                    }
                  />
                </div>

                <Button type="submit" className="w-full">
                  Change Password
                </Button>
              </form>
            </CardContent>
          </Card>
        </div>
      </main>
      <Dialog open={showVerifyPrompt} onOpenChange={setShowVerifyPrompt}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Verify OAuth2</DialogTitle>
            <DialogDescription>
              Verify your Google OAuth2 now to complete email update, or do it
              later.
            </DialogDescription>
          </DialogHeader>
          <div className="space-y-4">
            <div className="space-y-2">
              <Label htmlFor="dlg-client-id">Client ID</Label>
              <Input
                id="dlg-client-id"
                type="text"
                placeholder="Enter your Google OAuth Client ID"
                value={oauthClient.client_id}
                onChange={(e) =>
                  setOauthClient({ ...oauthClient, client_id: e.target.value })
                }
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="dlg-client-secret">Client Secret</Label>
              <Input
                id="dlg-client-secret"
                type="password"
                placeholder="Enter your Google OAuth Client Secret"
                value={oauthClient.client_secret}
                onChange={(e) =>
                  setOauthClient({
                    ...oauthClient,
                    client_secret: e.target.value,
                  })
                }
              />
            </div>
          </div>
          <DialogFooter>
            <Button
              variant="secondary"
              onClick={() => setShowVerifyPrompt(false)}
            >
              Verify Later
            </Button>
            <Button onClick={handleVerifyNow}>Verify Now</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
};

export default Profile;
