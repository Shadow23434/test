import { useState, useEffect } from "react";
import Navbar from "@/components/Navbar";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Checkbox } from "@/components/ui/checkbox";
import { Badge } from "@/components/ui/badge";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Button } from "@/components/ui/button";
import { emailService, Email } from "@/services/email.service";
import { authService } from "@/services/auth.service";
import { Mail, Loader2, ArrowUpDown, ExternalLink } from "lucide-react";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Progress } from "@/components/ui/progress";
import { PaginationCustom } from "@/components/ui/pagination-custom";

const Emails = () => {
  const [emails, setEmails] = useState<Email[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [fetchingGmail, setFetchingGmail] = useState(false);
  const [userId, setUserId] = useState<string | null>(null);
  const [sortConfig, setSortConfig] = useState<{ key: keyof Email; direction: 'asc' | 'desc' } | null>({ key: 'received_at', direction: 'desc' });
  const [filterDate, setFilterDate] = useState<string>("");
  const [filterStatus, setFilterStatus] = useState<string>("all");
  const [syncProgress, setSyncProgress] = useState(0);

  // Pagination state
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const ITEMS_PER_PAGE = 10;

  useEffect(() => {
    // Lấy userId từ API profile
    const fetchUserId = async () => {
      try {
        const profile = await authService.getProfile();
        if (profile?.userId) {
          setUserId(profile.userId);
        }
      } catch (err) {
        console.error("Error fetching user profile:", err);
      }
    };
    fetchUserId();
  }, []);

  useEffect(() => {
    fetchEmails();
  }, [currentPage, filterStatus, filterDate]);

  const fetchEmails = async () => {
    try {
      setLoading(true);
      setError(null);
      const { data, pagination } = await emailService.getEmails({
        page: currentPage,
        limit: ITEMS_PER_PAGE,
        status: filterStatus,
        date: filterDate
      });
      setEmails(data);
      setTotalPages(pagination.totalPages);
    } catch (err: any) {
      console.error("Error fetching emails:", err);
      setError(err.response?.data?.error || "Không thể tải danh sách email");
    } finally {
      setLoading(false);
    }
  };

  const handleToggleSeen = async (id: string) => {
    const email = emails.find((e) => e.id === id);
    if (!email) return;

    const newSeenStatus = !email.is_seen;

    // Optimistic update
    setEmails(
      emails.map((email) =>
        email.id === id ? { ...email, is_seen: newSeenStatus } : email
      )
    );

    try {
      await emailService.updateSeen(id, newSeenStatus);
    } catch (err: any) {
      console.error("Error updating email seen status:", err);
      // Revert on error
      setEmails(
        emails.map((email) =>
          email.id === id ? { ...email, is_seen: !newSeenStatus } : email
        )
      );
      alert(err.response?.data?.error || "Không thể cập nhật trạng thái email");
    }
  };

  const handleFetchGmail = async () => {
    // Nếu chưa có userId, thử lấy từ profile
    let currentUserId = userId;
    if (!currentUserId) {
      try {
        const profile = await authService.getProfile();
        currentUserId = profile?.userId || null;
        if (currentUserId) {
          setUserId(currentUserId);
        }
      } catch (err) {
        console.error("Error fetching profile:", err);
      }
    }

    if (!currentUserId) {
      setError("Không tìm thấy thông tin user. Vui lòng đăng nhập lại.");
      return;
    }

    try {
      setFetchingGmail(true);
      setError(null);
      setSyncProgress(10); // Start progress

      // Simulate progress while waiting for response (since backend doesn't stream progress)
      const interval = setInterval(() => {
        setSyncProgress((prev) => {
          if (prev >= 90) {
            clearInterval(interval);
            return 90;
          }
          return prev + 10;
        });
      }, 800);

      const gmailEmails = await emailService.fetchFullEmails(currentUserId);

      clearInterval(interval);
      setSyncProgress(100);

      console.log("Fetched Gmail emails:", gmailEmails);
      alert(`Đã lấy thành công ${gmailEmails.length} email từ Gmail!`);
      fetchEmails(); // Refresh list
    } catch (err: any) {
      console.error("Error fetching Gmail emails:", err);
      setError(err.response?.data?.error || "Không thể lấy email từ Gmail");
    } finally {
      setFetchingGmail(false);
      setTimeout(() => setSyncProgress(0), 1000); // Reset progress after 1s
    }
  };

  const getStatusColor = (status: string) => {
    const baseClasses = "w-[100px] justify-center text-center"; // Fixed width and centered text
    switch (status) {
      case "high":
        return `${baseClasses} bg-red-500 text-white hover:bg-red-600`;
      case "medium":
        return `${baseClasses} bg-yellow-500 text-white hover:bg-yellow-600`;
      case "low":
        return `${baseClasses} bg-gray-500 text-white hover:bg-gray-600`;
      case "new":
        return `${baseClasses} bg-blue-500 text-white`;
      default:
        return `${baseClasses} bg-muted text-muted-foreground`;
    }
  };

  const handleSort = (key: keyof Email) => {
    setSortConfig(current => ({
      key,
      direction: current?.key === key && current.direction === 'asc' ? 'desc' : 'asc'
    }));
    // Note: Sorting is currently client-side on the current page. 
    // Ideally, sorting should also be server-side. 
    // For now, we keep client-side sorting for the current page.
  };

  const sortedEmails = [...emails].sort((a, b) => {
    if (!sortConfig) return 0;
    const aValue = a[sortConfig.key] || "";
    const bValue = b[sortConfig.key] || "";
    if (aValue < bValue) return sortConfig.direction === 'asc' ? -1 : 1;
    if (aValue > bValue) return sortConfig.direction === 'asc' ? 1 : -1;
    return 0;
  });

  return (
    <div className="min-h-screen bg-background">
      <Navbar />

      <main className="container mx-auto px-4 py-8">
        <div className="mb-8 flex justify-between items-center">
          <div>
            <h1 className="text-3xl font-bold mb-2">Analyzed Emails</h1>
            <p className="text-muted-foreground">Review and manage your analyzed emails</p>
          </div>
          <Button
            onClick={handleFetchGmail}
            disabled={fetchingGmail || !userId}
            className="flex items-center gap-2"
          >
            {fetchingGmail ? (
              <>
                <Loader2 className="h-4 w-4 animate-spin" />
                Đang tải...
              </>
            ) : (
              <>
                <Mail className="h-4 w-4" />
                Sync 30 Email from Gmail
              </>
            )}
          </Button>
        </div>

        {fetchingGmail && (
          <div className="mb-6 space-y-2">
            <div className="flex justify-between text-sm text-muted-foreground">
              <span>Syncing emails...</span>
              <span>{syncProgress}%</span>
            </div>
            <Progress value={syncProgress} className="h-2" />
          </div>
        )}

        <Card>
          <CardHeader>
            <div className="flex justify-between items-center">
              <div>
                <CardTitle>Email List</CardTitle>
                <CardDescription>
                  {loading ? "Đang tải..." : `${emails.filter(e => !e.is_seen).length} unread emails on this page`}
                </CardDescription>
              </div>
              <div className="flex gap-2">
                <Input
                  type="date"
                  value={filterDate}
                  onChange={(e) => {
                    setFilterDate(e.target.value);
                    setCurrentPage(1); // Reset to page 1 on filter change
                  }}
                  className="w-[150px]"
                />
                <Select value={filterStatus} onValueChange={(val) => {
                  setFilterStatus(val);
                  setCurrentPage(1);
                }}>
                  <SelectTrigger className="w-[150px]">
                    <SelectValue placeholder="Filter by status" />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">All Status</SelectItem>
                    <SelectItem value="high">High Priority</SelectItem>
                    <SelectItem value="medium">Medium Priority</SelectItem>
                    <SelectItem value="low">Low Priority</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>
          </CardHeader>
          <CardContent>
            {error && (
              <div className="mb-4 p-4 bg-red-50 border border-red-200 rounded-md text-red-800">
                {error}
              </div>
            )}

            {loading ? (
              <div className="text-center py-8 text-muted-foreground">
                Đang tải dữ liệu...
              </div>
            ) : emails.length === 0 ? (
              <div className="text-center py-8 text-muted-foreground">
                Chưa có email nào
              </div>
            ) : (
              <>
                <Table>
                  <TableHeader>
                    <TableRow>
                      <TableHead className="w-12">Seen</TableHead>
                      <TableHead>Status</TableHead>
                      <TableHead className="w-[40%]">Subject & Description</TableHead>
                      <TableHead>Link</TableHead>
                      <TableHead
                        className="cursor-pointer hover:bg-muted/50"
                        onClick={() => handleSort('received_at')}
                      >
                        <div className="flex items-center gap-1">
                          Received
                          <ArrowUpDown className="h-4 w-4" />
                        </div>
                      </TableHead>
                    </TableRow>
                  </TableHeader>
                  <TableBody>
                    {sortedEmails.map((email) => (
                      <TableRow key={email.id} className={email.is_seen ? "opacity-60" : ""}>
                        <TableCell>
                          <Checkbox
                            checked={email.is_seen}
                            onCheckedChange={() => handleToggleSeen(email.id)}
                          />
                        </TableCell>
                        <TableCell>
                          <Badge className={getStatusColor(email.status)}>
                            {email.status}
                          </Badge>
                        </TableCell>
                        <TableCell>
                          <div className="flex flex-col gap-1">
                            <span className="font-bold">{email.subject || "No Subject"}</span>
                            {email.sender && (
                              <span className="text-xs text-muted-foreground">
                                From: {email.sender}
                              </span>
                            )}
                            <span className="text-sm text-gray-600">
                              {email.description || "No description"}
                            </span>
                          </div>
                        </TableCell>
                        <TableCell>
                          {email.link ? (
                            <a
                              href={email.link}
                              target="_blank"
                              rel="noopener noreferrer"
                              className="text-blue-500 hover:underline flex items-center gap-1"
                            >
                              Link <ExternalLink className="h-3 w-3" />
                            </a>
                          ) : (
                            <span className="text-muted-foreground text-sm">No link</span>
                          )}
                        </TableCell>
                        <TableCell className="text-muted-foreground">
                          {new Date(email.received_at || email.created_at).toLocaleString("vi-VN")}
                        </TableCell>
                      </TableRow>
                    ))}
                  </TableBody>
                </Table>

                <PaginationCustom
                  currentPage={currentPage}
                  totalPages={totalPages}
                  onPageChange={setCurrentPage}
                />
              </>
            )}
          </CardContent>
        </Card >
      </main >
    </div >
  );
};

export default Emails;
