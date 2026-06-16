import { useState, useEffect } from "react";
import { useNavigate } from "react-router-dom";
import Navbar from "@/components/Navbar";
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Label } from "@/components/ui/label";
import { Dialog, DialogContent, DialogDescription, DialogHeader, DialogTitle } from "@/components/ui/dialog";
import { Calendar, FileText, Loader2, ChevronLeft, ChevronRight } from "lucide-react";
import { meetingsService, type Meeting, type DataReport } from "@/services/meetings.service";
import { useToast } from "@/hooks/use-toast";

const ITEMS_PER_PAGE = 4;

const Meetings = () => {
  const navigate = useNavigate();
  const [viewFilter, setViewFilter] = useState("all");
  const [meetings, setMeetings] = useState<Meeting[]>([]);
  const [dataReports, setDataReports] = useState<DataReport[]>([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const { toast } = useToast();

  // Pagination states
  const [meetingsPage, setMeetingsPage] = useState(1);
  const [reportsPage, setReportsPage] = useState(1);

  // Meeting detail dialog states
  const [selectedMeeting, setSelectedMeeting] = useState<Meeting | null>(null);
  const [isDialogOpen, setIsDialogOpen] = useState(false);
  const [loadingMeetingDetail, setLoadingMeetingDetail] = useState(false);

  // Fetch data on component mount
  useEffect(() => {
    const fetchData = async () => {
      try {
        setLoading(true);
        setError(null);

        const [meetingsData, reportsData] = await Promise.all([
          meetingsService.getMeetings(),
          meetingsService.getDataReports(),
        ]);

        setMeetings(meetingsData);
        setDataReports(reportsData);
      } catch (err) {
        console.error("Error fetching data:", err);
        setError("Failed to load data. Please try again.");
        toast({
          title: "Error",
          description: "Failed to load meetings and reports",
          variant: "destructive",
        });
      } finally {
        setLoading(false);
      }
    };

    fetchData();
  }, [toast]);

  const showMeetings = viewFilter === "all" || viewFilter === "meetings";
  const showReports = viewFilter === "all" || viewFilter === "reports";

  // Pagination logic
  const paginatedMeetings = meetings.slice(
    (meetingsPage - 1) * ITEMS_PER_PAGE,
    meetingsPage * ITEMS_PER_PAGE
  );
  const totalMeetingsPages = Math.ceil(meetings.length / ITEMS_PER_PAGE);

  const paginatedReports = dataReports.slice(
    (reportsPage - 1) * ITEMS_PER_PAGE,
    reportsPage * ITEMS_PER_PAGE
  );
  const totalReportsPages = Math.ceil(dataReports.length / ITEMS_PER_PAGE);

  // Reset pagination when filter changes
  useEffect(() => {
    setMeetingsPage(1);
    setReportsPage(1);
  }, [viewFilter]);

  // Navigation handler
  const handleViewReport = (dataId: string) => {
    navigate(`/data-analysis?data_id=${dataId}`);
  };

  // Handle view meeting notes
  const handleViewMeetingNotes = async (meetingId: string) => {
    try {
      setLoadingMeetingDetail(true);
      const meetingDetail = await meetingsService.getMeetingById(meetingId);
      setSelectedMeeting(meetingDetail);
      setIsDialogOpen(true);
    } catch (err) {
      console.error("Error fetching meeting detail:", err);
      toast({
        title: "Error",
        description: "Failed to load meeting details",
        variant: "destructive",
      });
    } finally {
      setLoadingMeetingDetail(false);
    }
  };

  if (loading) {
    return (
      <div className="min-h-screen bg-background">
        <Navbar />
        <main className="container mx-auto px-4 py-8">
          <div className="flex items-center justify-center h-64">
            <Loader2 className="h-8 w-8 animate-spin text-primary" />
          </div>
        </main>
      </div>
    );
  }

  if (error) {
    return (
      <div className="min-h-screen bg-background">
        <Navbar />
        <main className="container mx-auto px-4 py-8">
          <Card>
            <CardContent className="pt-6">
              <p className="text-destructive text-center">{error}</p>
            </CardContent>
          </Card>
        </main>
      </div>
    );
  }

  return (
    <div className="min-h-screen bg-background">
      <Navbar />

      <main className="container mx-auto px-4 py-8">
        <div className="mb-8">
          <h1 className="text-3xl font-bold mb-2">Meetings & Reports</h1>
          <p className="text-muted-foreground">View meeting records and data analyst reports</p>
        </div>

        <Card className="mb-6">
          <CardHeader>
            <CardTitle>Filters</CardTitle>
          </CardHeader>
          <CardContent className="space-y-4">
            <div className="grid gap-4 md:grid-cols-2">
              <div className="space-y-2">
                <Label>Date Range</Label>
                <div className="flex gap-2">
                  <input
                    type="date"
                    className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm"
                  />
                  <span className="flex items-center">to</span>
                  <input
                    type="date"
                    className="flex h-10 w-full rounded-md border border-input bg-background px-3 py-2 text-sm"
                  />
                </div>
              </div>

              <div className="space-y-2">
                <Label htmlFor="view-filter">View</Label>
                <Select value={viewFilter} onValueChange={setViewFilter}>
                  <SelectTrigger id="view-filter">
                    <SelectValue />
                  </SelectTrigger>
                  <SelectContent>
                    <SelectItem value="all">Show All</SelectItem>
                    <SelectItem value="meetings">Show Meetings Only</SelectItem>
                    <SelectItem value="reports">Show Data Analyst Reports Only</SelectItem>
                  </SelectContent>
                </Select>
              </div>
            </div>
          </CardContent>
        </Card>

        <div className="space-y-6">
          {showMeetings && (
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Calendar className="h-5 w-5" />
                  Meetings
                </CardTitle>
                <CardDescription>{meetings.length} meeting records</CardDescription>
              </CardHeader>
              <CardContent>
                {meetings.length === 0 ? (
                  <p className="text-center text-muted-foreground py-8">No meetings found</p>
                ) : (
                  <>
                    <div className="space-y-4">
                      {paginatedMeetings.map((meeting) => (
                        <div
                          key={meeting.meeting_id}
                          className="flex items-center justify-between p-4 border rounded-lg hover:bg-secondary transition-colors"
                        >
                          <div className="space-y-1">
                            <h3 className="font-medium">{meeting.description}</h3>
                            <p className="text-sm text-muted-foreground">
                              {new Date(meeting.meeting_date).toLocaleString()}
                            </p>
                          </div>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() => handleViewMeetingNotes(meeting.meeting_id)}
                            disabled={loadingMeetingDetail}
                          >
                            {loadingMeetingDetail ? (
                              <Loader2 className="h-4 w-4 mr-2 animate-spin" />
                            ) : (
                              <FileText className="h-4 w-4 mr-2" />
                            )}
                            View Notes
                          </Button>
                        </div>
                      ))}
                    </div>

                    {/* Pagination for Meetings */}
                    {totalMeetingsPages > 1 && (
                      <div className="flex items-center justify-center gap-2 mt-6">
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() => setMeetingsPage(p => Math.max(1, p - 1))}
                          disabled={meetingsPage === 1}
                        >
                          <ChevronLeft className="h-4 w-4 mr-1" />
                          Previous
                        </Button>

                        <div className="flex gap-1">
                          {Array.from({ length: totalMeetingsPages }, (_, i) => i + 1).map((page) => (
                            <Button
                              key={page}
                              variant={meetingsPage === page ? "default" : "outline"}
                              size="sm"
                              onClick={() => setMeetingsPage(page)}
                              className="w-10"
                            >
                              {page}
                            </Button>
                          ))}
                        </div>

                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() => setMeetingsPage(p => Math.min(totalMeetingsPages, p + 1))}
                          disabled={meetingsPage === totalMeetingsPages}
                        >
                          Next
                          <ChevronRight className="h-4 w-4 ml-1" />
                        </Button>
                      </div>
                    )}
                  </>
                )}
              </CardContent>
            </Card>
          )}

          {showReports && (
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <FileText className="h-5 w-5" />
                  Data Analyst Reports
                </CardTitle>
                <CardDescription>{dataReports.length} reports available</CardDescription>
              </CardHeader>
              <CardContent>
                {dataReports.length === 0 ? (
                  <p className="text-center text-muted-foreground py-8">No reports found</p>
                ) : (
                  <>
                    <div className="space-y-4">
                      {paginatedReports.map((report) => (
                        <div
                          key={report.data_id}
                          className="flex items-center justify-between p-4 border rounded-lg hover:bg-secondary transition-colors"
                        >
                          <div className="space-y-1">
                            <h3 className="font-medium">{report.chart_title}</h3>
                            <p className="text-sm text-muted-foreground">{report.description}</p>
                            <p className="text-xs text-muted-foreground">{report.filename}</p>
                          </div>
                          <Button
                            variant="outline"
                            size="sm"
                            onClick={() => handleViewReport(report.data_id)}
                          >
                            View Report
                          </Button>
                        </div>
                      ))}
                    </div>

                    {/* Pagination for Data Reports */}
                    {totalReportsPages > 1 && (
                      <div className="flex items-center justify-center gap-2 mt-6">
                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() => setReportsPage(p => Math.max(1, p - 1))}
                          disabled={reportsPage === 1}
                        >
                          <ChevronLeft className="h-4 w-4 mr-1" />
                          Previous
                        </Button>

                        <div className="flex gap-1">
                          {Array.from({ length: totalReportsPages }, (_, i) => i + 1).map((page) => (
                            <Button
                              key={page}
                              variant={reportsPage === page ? "default" : "outline"}
                              size="sm"
                              onClick={() => setReportsPage(page)}
                              className="w-10"
                            >
                              {page}
                            </Button>
                          ))}
                        </div>

                        <Button
                          variant="outline"
                          size="sm"
                          onClick={() => setReportsPage(p => Math.min(totalReportsPages, p + 1))}
                          disabled={reportsPage === totalReportsPages}
                        >
                          Next
                          <ChevronRight className="h-4 w-4 ml-1" />
                        </Button>
                      </div>
                    )}
                  </>
                )}
              </CardContent>
            </Card>
          )}
        </div>
      </main>

      {/* Meeting Detail Dialog */}
      <Dialog open={isDialogOpen} onOpenChange={setIsDialogOpen}>
        <DialogContent className="max-w-3xl max-h-[80vh] overflow-y-auto">
          <DialogHeader>
            <DialogTitle className="flex items-center gap-2">
              <Calendar className="h-5 w-5" />
              Meeting Notes
            </DialogTitle>
            <DialogDescription>
              Detailed information about the meeting
            </DialogDescription>
          </DialogHeader>

          {selectedMeeting && (
            <div className="space-y-4 mt-4">
              <div className="border-b pb-4">
                <h3 className="font-semibold text-lg mb-2">{selectedMeeting.description}</h3>
                <p className="text-sm text-muted-foreground">
                  <span className="font-medium">Date:</span> {new Date(selectedMeeting.meeting_date).toLocaleString()}
                </p>
                {selectedMeeting.created_at && (
                  <p className="text-sm text-muted-foreground">
                    <span className="font-medium">Created:</span> {new Date(selectedMeeting.created_at).toLocaleString()}
                  </p>
                )}
              </div>

              <div>
                <h4 className="font-semibold mb-2">Content</h4>
                <div className="bg-muted p-4 rounded-lg">
                  <pre className="whitespace-pre-wrap text-sm font-mono">
                    {selectedMeeting.description}
                  </pre>
                </div>
              </div>

              {selectedMeeting.file_path && (
                <div>
                  <h4 className="font-semibold mb-2">Attachment</h4>
                  <p className="text-sm text-muted-foreground">
                    <FileText className="h-4 w-4 inline mr-1" />
                    {selectedMeeting.file_path}
                  </p>
                </div>
              )}

              <div className="flex justify-end pt-4">
                <Button onClick={() => setIsDialogOpen(false)}>
                  Close
                </Button>
              </div>
            </div>
          )}
        </DialogContent>
      </Dialog>
    </div>
  );
};

export default Meetings;
