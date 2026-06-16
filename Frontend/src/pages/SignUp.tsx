import { useState } from "react";
import { Link, useNavigate } from "react-router-dom";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import {
  Card,
  CardContent,
  CardDescription,
  CardFooter,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { toast } from "sonner";
import { authService } from "@/services/auth.service";
import AuthLeftPanel from "@/components/AuthLeftPanel";

const SignUp = () => {
  const navigate = useNavigate();
  const [formData, setFormData] = useState({
    fullName: "",
    gmail: "",
    phone: "",
    date: "",
    password: "",
    confirmPassword: "",
  });
  const [errors, setErrors] = useState<{
    fullName?: string;
    gmail?: string;
    phone?: string;
    date?: string;
    password?: string;
    confirmPassword?: string;
  }>({});
  const [isSubmitting, setIsSubmitting] = useState(false);

  const setField = (key: keyof typeof formData, value: string) => {
    setFormData((prev) => ({ ...prev, [key]: value }));
    if (errors[key]) {
      setErrors((prev) => ({ ...prev, [key]: undefined }));
    }
  };

  const validate = () => {
    const nextErrors: typeof errors = {};

    if (!formData.fullName.trim()) nextErrors.fullName = "Vui lòng nhập họ tên";
    if (!formData.gmail.trim()) nextErrors.gmail = "Vui lòng nhập email";
    if (formData.gmail && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(formData.gmail))
      nextErrors.gmail = "Email không hợp lệ";

    if (!formData.password) nextErrors.password = "Vui lòng nhập mật khẩu";
    if (formData.password && formData.password.length < 8)
      nextErrors.password = "Mật khẩu phải có ít nhất 8 ký tự";

    if (!formData.confirmPassword)
      nextErrors.confirmPassword = "Vui lòng xác nhận mật khẩu";
    if (
      formData.password &&
      formData.confirmPassword &&
      formData.password !== formData.confirmPassword
    )
      nextErrors.confirmPassword = "Mật khẩu xác nhận không khớp";

    if (formData.phone && !/^\+?\d{9,15}$/.test(formData.phone))
      nextErrors.phone = "Số điện thoại không hợp lệ";

    if (formData.date && !/^\d{4}-\d{2}-\d{2}$/.test(formData.date))
      nextErrors.date = "Ngày sinh không hợp lệ (YYYY-MM-DD)";

    setErrors(nextErrors);
    return Object.keys(nextErrors).length === 0;
  };

  const handleSignUp = async (e: React.FormEvent) => {
    e.preventDefault();

    setErrors({});
    if (!validate()) return;

    try {
      setIsSubmitting(true);
      const payload = {
        gmail: formData.gmail,
        password: formData.password,
        fullName: formData.fullName,
        phone: formData.phone || undefined,
        date: formData.date || undefined,
      };

      const res = await authService.register(payload);

      if (res?.status === "success") {
        toast.success("Tạo tài khoản thành công! Vui lòng đăng nhập.");
        navigate("/login");
      } else {
        toast.error(res?.message || "Đăng ký thất bại");
      }
    } catch (err: any) {
      const message =
        err?.response?.data?.message ||
        err?.message ||
        "Có lỗi xảy ra khi đăng ký";

      // Map lỗi backend vào từng field
      const lower = String(message).toLowerCase();
      const fieldErrors: typeof errors = {};
      if (lower.includes("gmail")) fieldErrors.gmail = message;
      else if (lower.includes("email")) fieldErrors.gmail = message;
      if (lower.includes("số điện thoại") || lower.includes("phone"))
        fieldErrors.phone = message;
      if (lower.includes("mật khẩu")) fieldErrors.password = message;

      if (Object.keys(fieldErrors).length) setErrors(fieldErrors);
      toast.error(message);
    } finally {
      setIsSubmitting(false);
    }
  };

  const inputClass = (hasError?: boolean) =>
    hasError ? "border-destructive" : undefined;

  return (
    <div className="min-h-screen flex bg-secondary">
      <AuthLeftPanel />
      <div className="flex flex-1 items-center justify-center p-4">
        <Card className="w-full max-w-md">
          <CardHeader className="space-y-1">
            <CardTitle className="text-2xl">Create an account</CardTitle>
            <CardDescription>
              Enter your information to get started
            </CardDescription>
          </CardHeader>
          <form onSubmit={handleSignUp}>
            <CardContent className="space-y-4">
              <div className="space-y-2">
                <Label htmlFor="fullName">Full Name</Label>
                <Input
                  id="fullName"
                  placeholder="John Doe"
                  value={formData.fullName}
                  onChange={(e) => setField("fullName", e.target.value)}
                  className={inputClass(!!errors.fullName)}
                  aria-invalid={!!errors.fullName}
                  aria-describedby={
                    errors.fullName ? "fullName-error" : undefined
                  }
                />
                {errors.fullName && (
                  <p id="fullName-error" className="text-sm text-destructive">
                    {errors.fullName}
                  </p>
                )}
              </div>
              <div className="space-y-2">
                <Label htmlFor="gmail">Email</Label>
                <Input
                  id="gmail"
                  type="email"
                  placeholder="john@example.com"
                  value={formData.gmail}
                  onChange={(e) => setField("gmail", e.target.value)}
                  className={inputClass(!!errors.gmail)}
                  aria-invalid={!!errors.gmail}
                  aria-describedby={errors.gmail ? "gmail-error" : undefined}
                />
                {errors.gmail && (
                  <p id="gmail-error" className="text-sm text-destructive">
                    {errors.gmail}
                  </p>
                )}
              </div>
              <div className="space-y-2">
                <Label htmlFor="phone">Phone (optional)</Label>
                <Input
                  id="phone"
                  type="tel"
                  placeholder="0123456789"
                  value={formData.phone}
                  onChange={(e) => setField("phone", e.target.value)}
                  className={inputClass(!!errors.phone)}
                  aria-invalid={!!errors.phone}
                  aria-describedby={errors.phone ? "phone-error" : undefined}
                />
                {errors.phone && (
                  <p id="phone-error" className="text-sm text-destructive">
                    {errors.phone}
                  </p>
                )}
              </div>
              <div className="space-y-2">
                <Label htmlFor="date">Date of Birth (optional)</Label>
                <Input
                  id="date"
                  type="date"
                  value={formData.date}
                  onChange={(e) => setField("date", e.target.value)}
                  className={inputClass(!!errors.date)}
                  aria-invalid={!!errors.date}
                  aria-describedby={errors.date ? "date-error" : undefined}
                />
                {errors.date && (
                  <p id="date-error" className="text-sm text-destructive">
                    {errors.date}
                  </p>
                )}
              </div>
              <div className="space-y-2">
                <Label htmlFor="password">Password</Label>
                <Input
                  id="password"
                  type="password"
                  value={formData.password}
                  onChange={(e) => setField("password", e.target.value)}
                  className={inputClass(!!errors.password)}
                  aria-invalid={!!errors.password}
                  aria-describedby={
                    errors.password ? "password-error" : undefined
                  }
                />
                {errors.password && (
                  <p id="password-error" className="text-sm text-destructive">
                    {errors.password}
                  </p>
                )}
              </div>
              <div className="space-y-2">
                <Label htmlFor="confirmPassword">Confirm Password</Label>
                <Input
                  id="confirmPassword"
                  type="password"
                  value={formData.confirmPassword}
                  onChange={(e) => setField("confirmPassword", e.target.value)}
                  className={inputClass(!!errors.confirmPassword)}
                  aria-invalid={!!errors.confirmPassword}
                  aria-describedby={
                    errors.confirmPassword ? "confirmPassword-error" : undefined
                  }
                />
                {errors.confirmPassword && (
                  <p
                    id="confirmPassword-error"
                    className="text-sm text-destructive"
                  >
                    {errors.confirmPassword}
                  </p>
                )}
              </div>
            </CardContent>
            <CardFooter className="flex flex-col gap-4">
              <Button type="submit" className="w-full" disabled={isSubmitting}>
                {isSubmitting ? "Signing Up..." : "Sign Up"}
              </Button>
              <p className="text-sm text-muted-foreground text-center">
                Already have an account?{" "}
                <Link to="/login" className="text-primary hover:underline">
                  Login
                </Link>
              </p>
              <Button asChild variant="outline" className="w-full mt-2">
                <Link to="/">Quay về trang chủ</Link>
              </Button>
            </CardFooter>
          </form>
        </Card>
      </div>
    </div>
  );
};

export default SignUp;
