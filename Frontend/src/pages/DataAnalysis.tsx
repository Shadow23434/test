import { useState, useEffect } from "react";
import { useSearchParams } from "react-router-dom";
import Navbar from "@/components/Navbar";
import {
  Card,
  CardContent,
  CardDescription,
  CardHeader,
  CardTitle,
} from "@/components/ui/card";
import { Button } from "@/components/ui/button";
import {
  Upload,
  FileText,
  TrendingUp,
  Lightbulb,
  BarChart3,
  MessageSquare,
  Loader2,
  Activity,
  Target,
} from "lucide-react";
import { toast } from "sonner";
import { dataAnalystService } from "@/services/dataAnalyst.service";
import {
  ChartContainer,
  ChartTooltip,
  ChartTooltipContent,
} from "@/components/ui/chart";
import {
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid,
  LineChart,
  Line,
  PieChart,
  Pie,
  Cell,
  Legend,
  ResponsiveContainer,
  Area,
  AreaChart,
} from "recharts";
import { Textarea } from "@/components/ui/textarea";
import { Input } from "@/components/ui/input";

// Màu sắc đẹp cho biểu đồ - gradient professional
const CHART_COLORS = {
  primary: "#3b82f6", // blue-500
  secondary: "#8b5cf6", // violet-500
  success: "#10b981", // green-500
  warning: "#f59e0b", // amber-500
  danger: "#ef4444", // red-500
  info: "#06b6d4", // cyan-500
};

const GRADIENT_COLORS = [
  "#3b82f6",
  "#8b5cf6",
  "#ec4899",
  "#f59e0b",
  "#10b981",
  "#06b6d4",
  "#6366f1",
  "#14b8a6",
];

const DataAnalysis = () => {
  const [file, setFile] = useState<File | null>(null);
  const [isUploading, setIsUploading] = useState(false);
  const [analysisData, setAnalysisData] = useState<{
    data_id: string;
    all_fields?: string[];
    selected_field?: string;
    reason?: string;
    main_chart?: {
      type: "bar" | "line" | "pie" | "scatter";
      title: string;
      x_field?: string;
      y_field?: string;
      x_label?: string;
      y_label?: string;
      data?: Array<{ x: string | number; y: number }>;
    };
    trend_chart?: {
      has_time_data?: boolean;
      type: "bar" | "line" | "pie" | "scatter";
      title: string;
      x_field?: string;
      y_field?: string;
      x_label?: string;
      y_label?: string;
      data?: Array<{ x: string | number; y: number }>;
    };
    // Backward compatibility
    chart?: {
      type: "bar" | "line" | "pie" | "scatter";
      title: string;
      x_field?: string;
      y_field?: string;
      x_label?: string;
      y_label?: string;
      data?: Array<{ x: string | number; y: number }>;
    };
    insight: string;
    recommendation: string;
    filename: string;
  } | null>(null);
  const [question, setQuestion] = useState("");
  const [answer, setAnswer] = useState("");
  const [isAsking, setIsAsking] = useState(false);

  const [filterDate, setFilterDate] = useState<string>("");
  const [isLoadingList, setIsLoadingList] = useState(false);
  const [availableDatasets, setAvailableDatasets] = useState<
    {
      data_id: string;
      filename: string;
      created_at: string;
      chart_title: string;
    }[]
  >([]);

  const [searchParams] = useSearchParams();

  // Sample data for demo chart (will be replaced with real data)
  const sampleChartData = [
    { name: "Q1", value: 400 },
    { name: "Q2", value: 300 },
    { name: "Q3", value: 500 },
    { name: "Q4", value: 450 },
  ];

  // Hàm format số với đơn vị
  const formatNumber = (num: number) => {
    if (num >= 1000000) return `${(num / 1000000).toFixed(1)}M`;
    if (num >= 1000) return `${(num / 1000).toFixed(1)}K`;
    return num.toFixed(0);
  };

  // Custom tooltip đẹp hơn
  const CustomTooltip = ({ active, payload, label }: any) => {
    if (active && payload && payload.length) {
      return (
        <div className="bg-background border border-border rounded-lg shadow-lg p-3">
          <p className="font-semibold text-sm mb-1">{label}</p>
          <p className="text-primary font-bold text-lg">
            {payload[0].value.toLocaleString()}
          </p>
        </div>
      );
    }
    return null;
  };

  const handleFileChange = (e: React.ChangeEvent<HTMLInputElement>) => {
    if (e.target.files && e.target.files[0]) {
      setFile(e.target.files[0]);
    }
  };

  const handleUpload = async () => {
    if (!file) {
      toast.error("Vui lòng chọn file trước");
      return;
    }

    try {
      setIsUploading(true);
      // Reset analysisData để ẩn nhận định cũ
      setAnalysisData(null);
      setAnswer("");
      setQuestion("");

      // Sử dụng polling để chờ backend xử lý xong
      const response = await dataAnalystService.uploadAndAnalyzeWithPolling(
        file
      );

      // Kiểm tra response có success flag không
      if (response.success === false) {
        throw new Error(response.message || "Phân tích thất bại");
      }

      // Debug log
      console.log("📥 Response received:", response);
      console.log("📊 main_chart:", response.main_chart);
      console.log("📊 trend_chart:", response.trend_chart);
      console.log("📊 chart (backward compat):", response.chart);

      setAnalysisData({
        data_id: response.data_id,
        all_fields: response.all_fields,
        selected_field: response.selected_field,
        reason: response.reason,
        main_chart: response.main_chart || response.chart,
        trend_chart: response.trend_chart,
        chart: response.chart, // backward compatibility
        insight: response.insight,
        recommendation: response.recommendation,
        filename: file.name,
      });

      console.log("✅ analysisData set with main_chart:", response.main_chart);

      toast.success("Phân tích dữ liệu thành công!");
    } catch (err: any) {
      console.error("Upload error:", err);
      toast.error(
        err?.response?.data?.message ||
        err?.message ||
        "Có lỗi xảy ra khi phân tích dữ liệu"
      );
    } finally {
      setIsUploading(false);
    }
  };

  const handleAskAI = async () => {
    if (!analysisData?.data_id) {
      toast.error("Vui lòng phân tích dữ liệu trước khi hỏi AI");
      return;
    }
    if (!question.trim()) {
      toast.error("Vui lòng nhập câu hỏi");
      return;
    }
    try {
      setIsAsking(true);
      setAnswer("");
      const res = await dataAnalystService.askAI(
        analysisData.data_id,
        question
      );
      setAnswer(res.answer);
    } catch (err: any) {
      toast.error(
        err?.response?.data?.message || "Không thể gửi câu hỏi đến AI"
      );
    } finally {
      setIsAsking(false);
    }
  };

  const handleFetchByDate = async () => {
    if (!filterDate) {
      toast.error("Vui lòng chọn ngày");
      return;
    }
    try {
      setIsLoadingList(true);
      const list = await dataAnalystService.listByDate(filterDate);
      setAvailableDatasets(list);
      if (list.length === 0) {
        toast.info("Không có dữ liệu nào trong ngày đã chọn");
      }
    } catch (err: any) {
      toast.error(
        err?.response?.data?.message || "Không thể tải danh sách dữ liệu"
      );
    } finally {
      setIsLoadingList(false);
    }
  };

  const handleLoadDataset = async (dataId: string, filename: string) => {
    try {
      const data = await dataAnalystService.getAnalyzedData(dataId);

      console.log("📥 Loaded dataset:", data);
      console.log("📊 main_chart:", data.main_chart);
      console.log("📊 trend_chart:", data.trend_chart);

      setAnalysisData({
        data_id: data.data_id,
        main_chart: data.main_chart || data.chart,
        trend_chart: data.trend_chart,
        chart: data.chart, // backward compatibility
        insight: data.insight || data.description || "",
        recommendation: data.recommendation || "",
        filename,
      });
      setAnswer("");
      setQuestion("");
      toast.success("Đã tải lại dataset");
    } catch (err: any) {
      toast.error(err?.response?.data?.message || "Không thể tải dataset");
    }
  };

  // Auto-load report from URL parameter
  useEffect(() => {
    const dataId = searchParams.get('data_id');
    if (dataId) {
      console.log("📥 Auto-loading report from URL:", dataId);
      handleLoadDataset(dataId, "Report from Meetings");
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [searchParams]);

  const renderChart = (chart?: typeof analysisData.main_chart) => {
    if (!chart) return null;

    const chartType = chart.type;
    const rawData = chart.data;

    // Debug log
    console.log("📊 Chart data:", rawData);
    console.log("📊 Chart type:", chartType);

    // Kiểm tra data có tồn tại không
    if (!rawData || !Array.isArray(rawData) || rawData.length === 0) {
      return (
        <div className="flex items-center justify-center h-[420px] text-muted-foreground">
          <p>Không có dữ liệu để hiển thị biểu đồ</p>
        </div>
      );
    }

    if (chartType === "bar") {
      return (
        <div className="w-full h-[480px]">
          <ResponsiveContainer width="100%" height="100%">
            <BarChart
              data={rawData}
              margin={{ top: 0, right: 30, left: 20, bottom: 60 }}
            >
              <defs>
                <linearGradient id="colorBar" x1="0" y1="0" x2="0" y2="1">
                  <stop
                    offset="5%"
                    stopColor={CHART_COLORS.primary}
                    stopOpacity={0.9}
                  />
                  <stop
                    offset="95%"
                    stopColor={CHART_COLORS.secondary}
                    stopOpacity={0.7}
                  />
                </linearGradient>
              </defs>
              <CartesianGrid
                strokeDasharray="3 3"
                stroke="#e5e7eb"
                opacity={0.5}
              />
              <XAxis
                dataKey="x"
                angle={-45}
                textAnchor="end"
                height={80}
                tick={{ fill: "#6b7280", fontSize: 12 }}
                label={{
                  value: chart.x_label || "",
                  position: "insideBottom",
                  offset: -10,
                  style: { fill: "#374151", fontWeight: 600, fontSize: 13 },
                }}
              />
              <YAxis
                tick={{ fill: "#6b7280", fontSize: 12 }}
                tickFormatter={formatNumber}
                label={{
                  value: chart.y_label || "",
                  angle: -90,
                  position: "insideLeft",
                  style: { fill: "#374151", fontWeight: 600, fontSize: 13 },
                }}
              />
              <ChartTooltip
                content={<CustomTooltip />}
                cursor={{ fill: "rgba(59, 130, 246, 0.1)" }}
              />
              <Bar
                dataKey="y"
                fill="url(#colorBar)"
                radius={[8, 8, 0, 0]}
                animationDuration={1000}
                name={chart.y_label || "Giá trị"}
              />
              <Legend
                verticalAlign="bottom"
                height={50}
                wrapperStyle={{ paddingTop: "30px" }}
                iconType="circle"
              />
            </BarChart>
          </ResponsiveContainer>
        </div>
      );
    }

    if (chartType === "line") {
      return (
        <div className="w-full h-[480px]">
          <ResponsiveContainer width="100%" height="100%">
            <AreaChart
              data={rawData}
              margin={{ top: 20, right: 30, left: 20, bottom: 60 }}
            >
              <defs>
                <linearGradient id="colorLine" x1="0" y1="0" x2="0" y2="1">
                  <stop
                    offset="5%"
                    stopColor={CHART_COLORS.info}
                    stopOpacity={0.8}
                  />
                  <stop
                    offset="95%"
                    stopColor={CHART_COLORS.info}
                    stopOpacity={0.1}
                  />
                </linearGradient>
              </defs>
              <CartesianGrid
                strokeDasharray="3 3"
                stroke="#e5e7eb"
                opacity={0.5}
              />
              <XAxis
                dataKey="x"
                angle={-45}
                textAnchor="end"
                height={80}
                tick={{ fill: "#6b7280", fontSize: 12 }}
                label={{
                  value: chart.x_label || "",
                  position: "insideBottom",
                  offset: -10,
                  style: { fill: "#374151", fontWeight: 600, fontSize: 13 },
                }}
              />
              <YAxis
                tick={{ fill: "#6b7280", fontSize: 12 }}
                tickFormatter={formatNumber}
                label={{
                  value: chart.y_label || "",
                  angle: -90,
                  position: "insideLeft",
                  style: { fill: "#374151", fontWeight: 600, fontSize: 13 },
                }}
              />
              <ChartTooltip content={<CustomTooltip />} />
              <Area
                type="monotone"
                dataKey="y"
                stroke={CHART_COLORS.info}
                strokeWidth={3}
                fill="url(#colorLine)"
                animationDuration={1500}
                name={chart.y_label || "Giá trị"}
              />
              <Legend
                verticalAlign="bottom"
                height={50}
                wrapperStyle={{ paddingTop: "30px" }}
                iconType="circle"
              />
            </AreaChart>
          </ResponsiveContainer>
        </div>
      );
    }

    if (chartType === "pie") {
      return (
        <div className="w-full h-[480px]">
          <ResponsiveContainer width="100%" height="100%">
            <PieChart>
              <defs>
                {GRADIENT_COLORS.map((color, idx) => (
                  <linearGradient
                    key={`gradient-${idx}`}
                    id={`pieGradient${idx}`}
                    x1="0"
                    y1="0"
                    x2="1"
                    y2="1"
                  >
                    <stop offset="0%" stopColor={color} stopOpacity={0.9} />
                    <stop offset="100%" stopColor={color} stopOpacity={0.6} />
                  </linearGradient>
                ))}
              </defs>
              <Pie
                data={rawData}
                cx="50%"
                cy="50%"
                labelLine={true}
                label={({ x, percent }: any) =>
                  `${x}: ${(percent * 100).toFixed(1)}%`
                }
                outerRadius={140}
                innerRadius={60}
                fill="#8884d8"
                dataKey="y"
                animationDuration={1200}
                paddingAngle={3}
              >
                {rawData.map((entry: any, index: number) => (
                  <Cell
                    key={`cell-${index}`}
                    fill={`url(#pieGradient${index % GRADIENT_COLORS.length})`}
                    stroke="#fff"
                    strokeWidth={2}
                  />
                ))}
              </Pie>
              <ChartTooltip content={<CustomTooltip />} />
              <Legend
                verticalAlign="bottom"
                height={50}
                wrapperStyle={{ paddingTop: "30px" }}
                iconType="circle"
              />
            </PieChart>
          </ResponsiveContainer>
        </div>
      );
    }

    return null;
  };

  return (
    <div className="min-h-screen bg-background">
      <Navbar />

      <main className="container mx-auto px-4 py-8 max-w-7xl">
        <div className="mb-8 flex flex-col gap-2">
          <h1 className="text-3xl font-bold">Phân tích dữ liệu</h1>
          <p className="text-muted-foreground">
            Tải lên, xem lại và đặt câu hỏi về dữ liệu đã phân tích
          </p>
        </div>

        <div className="grid grid-cols-1 lg:grid-cols-3 gap-6">
          {/* Sidebar (sticky on large screens) */}
          <div className="lg:col-span-1 space-y-6 lg:sticky lg:top-24 self-start">
            {/* Filter & History Card (moved to top) */}
            <Card>
              <CardHeader>
                <CardTitle>Lọc và xem lại dữ liệu</CardTitle>
                <CardDescription>
                  Chọn ngày để xem các file đã phân tích
                </CardDescription>
              </CardHeader>
              <CardContent className="space-y-3">
                <div className="flex items-center gap-2">
                  <Input
                    type="date"
                    value={filterDate}
                    onChange={(e) => setFilterDate(e.target.value)}
                  />
                  <Button
                    onClick={handleFetchByDate}
                    disabled={!filterDate || isLoadingList}
                  >
                    {isLoadingList ? "Đang tải..." : "Tìm"}
                  </Button>
                </div>
                <div className="space-y-2 max-h-60 overflow-auto">
                  {availableDatasets.length === 0 ? (
                    <p className="text-xs text-muted-foreground">
                      Chưa có bản ghi nào vào ngày đã chọn
                    </p>
                  ) : (
                    availableDatasets.map((ds) => (
                      <div
                        key={ds.data_id}
                        className="flex items-center justify-between rounded border p-2 hover:bg-muted cursor-pointer"
                        onClick={() =>
                          handleLoadDataset(ds.data_id, ds.filename)
                        }
                      >
                        <div className="min-w-0">
                          <p className="text-sm font-medium truncate">
                            {ds.filename}
                          </p>
                          <p className="text-[10px] text-muted-foreground truncate">
                            {new Date(ds.created_at).toLocaleString()} —{" "}
                            {ds.chart_title}
                          </p>
                        </div>
                        <Button size="sm" variant="secondary">
                          Xem
                        </Button>
                      </div>
                    ))
                  )}
                </div>
              </CardContent>
            </Card>

            {/* Upload */}
            <Card>
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <Upload className="h-5 w-5" />
                  Tải lên file mới
                </CardTitle>
                <CardDescription>Hỗ trợ CSV/XLSX, tối đa 10MB</CardDescription>
              </CardHeader>
              <CardContent className="space-y-4">
                <div className="border-2 border-dashed border-border rounded-lg p-8 text-center hover:border-primary transition-colors">
                  {isUploading ? (
                    <Loader2 className="h-12 w-12 mx-auto mb-4 text-primary animate-spin" />
                  ) : (
                    <Upload className="h-12 w-12 mx-auto mb-4 text-muted-foreground" />
                  )}
                  <div className="space-y-2">
                    <label htmlFor="file-upload" className="cursor-pointer">
                      <span className="text-primary hover:underline">
                        Click để tải lên
                      </span>
                      <span className="text-muted-foreground">
                        {" "}
                        hoặc kéo thả
                      </span>
                    </label>
                    <input
                      id="file-upload"
                      type="file"
                      className="hidden"
                      accept=".csv,.xlsx,.xls"
                      onChange={handleFileChange}
                      disabled={isUploading}
                    />
                    <p className="text-xs text-muted-foreground">
                      CSV, XLSX, hoặc XLS (tối đa 10MB)
                    </p>
                  </div>
                </div>

                {file && (
                  <div className="flex items-center justify-between p-4 bg-secondary rounded-lg">
                    <div className="flex items-center gap-2">
                      <FileText className="h-4 w-4 text-muted-foreground" />
                      <span className="text-sm font-medium">{file.name}</span>
                    </div>
                    <Button onClick={handleUpload} disabled={isUploading}>
                      {isUploading ? (
                        <span className="flex items-center gap-2">
                          <Loader2 className="h-4 w-4 animate-spin" /> Đang xử
                          lý...
                        </span>
                      ) : (
                        "Phân tích"
                      )}
                    </Button>
                  </div>
                )}
              </CardContent>
            </Card>

            {/* Ask AI Card - Moved to sidebar */}
            {analysisData && (
              <Card className="border-l-4 border-l-green-500">
                <CardHeader className="bg-gradient-to-r from-green-500/5 to-transparent">
                  <CardTitle className="flex items-center gap-2">
                    <MessageSquare className="h-5 w-5 text-green-600" />
                    Hỏi AI về dữ liệu
                  </CardTitle>
                  <CardDescription>
                    Đặt câu hỏi để hiểu sâu hơn về dữ liệu
                  </CardDescription>
                </CardHeader>
                <CardContent className="space-y-3">
                  <Textarea
                    placeholder="Ví dụ: Doanh thu tăng mạnh ở quý nào?"
                    value={question}
                    onChange={(e) => setQuestion(e.target.value)}
                    disabled={isAsking}
                    rows={3}
                    className="text-sm"
                  />
                  <Button
                    onClick={handleAskAI}
                    disabled={isAsking || !question.trim()}
                    className="w-full"
                    size="sm"
                  >
                    {isAsking ? (
                      <span className="flex items-center gap-2">
                        <Loader2 className="h-4 w-4 animate-spin" />
                        Đang hỏi...
                      </span>
                    ) : (
                      <span className="flex items-center gap-2">
                        <MessageSquare className="h-4 w-4" />
                        Hỏi AI
                      </span>
                    )}
                  </Button>
                  {answer && (
                    <div className="mt-3 rounded-lg border p-3 bg-green-50 dark:bg-green-950/20 border-green-200 dark:border-green-800 max-h-60 overflow-y-auto">
                      <p className="text-xs font-semibold mb-2 text-green-700 dark:text-green-400 flex items-center gap-1">
                        <Lightbulb className="h-3 w-3" />
                        Câu trả lời:
                      </p>
                      <p className="text-sm whitespace-pre-wrap text-foreground/90 leading-relaxed">
                        {answer}
                      </p>
                    </div>
                  )}
                </CardContent>
              </Card>
            )}

            {/* Insights - Collapsed version */}
            {analysisData && (
              <Card className="border-l-4 border-l-primary">
                <CardHeader className="bg-gradient-to-r from-primary/5 to-transparent">
                  <CardTitle className="flex items-center gap-2">
                    <Lightbulb className="h-5 w-5 text-yellow-500" />
                    Nhận định từ AI
                  </CardTitle>
                  <CardDescription>
                    Phân tích & khuyến nghị dựa trên dữ liệu
                  </CardDescription>
                </CardHeader>
                <CardContent>
                  <div className="space-y-4">
                    {/* Thông tin trường được chọn - Compact */}
                    {analysisData.selected_field && (
                      <div className="p-3 bg-gradient-to-r from-primary/10 to-primary/5 rounded-lg border border-primary/20">
                        <p className="text-xs font-semibold mb-1">
                          🎯 Trường phân tích:
                          <span className="text-primary ml-1">
                            {analysisData.selected_field}
                          </span>
                        </p>
                        {analysisData.reason && (
                          <p className="text-[10px] text-muted-foreground leading-relaxed">
                            {analysisData.reason}
                          </p>
                        )}
                      </div>
                    )}

                    {/* Phân tích - Compact with max-height */}
                    <div className="bg-blue-50 dark:bg-blue-950/20 p-3 rounded-lg border border-blue-200 dark:border-blue-800">
                      <h4 className="font-bold mb-2 flex items-center gap-2 text-blue-700 dark:text-blue-400 text-xs">
                        <TrendingUp className="h-4 w-4" />
                        Phân tích
                      </h4>
                      <div className="text-xs text-foreground/90 leading-relaxed space-y-1 max-h-32 overflow-y-auto">
                        {analysisData.insight
                          ?.split("\n")
                          .slice(0, 3)
                          .map((line, idx) => (
                            <p
                              key={idx}
                              className="pl-2 border-l border-blue-300 dark:border-blue-700"
                            >
                              {line}
                            </p>
                          ))}
                      </div>
                    </div>

                    {/* Khuyến nghị - Compact */}
                    {analysisData.recommendation && (
                      <div className="bg-amber-50 dark:bg-amber-950/20 p-3 rounded-lg border border-amber-200 dark:border-amber-800">
                        <h4 className="font-bold mb-2 flex items-center gap-2 text-amber-700 dark:text-amber-400 text-xs">
                          <BarChart3 className="h-4 w-4" />
                          Khuyến nghị
                        </h4>
                        <div className="text-xs text-foreground/90 leading-relaxed space-y-1 max-h-32 overflow-y-auto">
                          {analysisData.recommendation
                            ?.split("\n")
                            .slice(0, 3)
                            .map((line, idx) => (
                              <p
                                key={idx}
                                className="pl-2 border-l border-amber-300 dark:border-amber-700"
                              >
                                {line}
                              </p>
                            ))}
                        </div>
                      </div>
                    )}
                  </div>
                </CardContent>
              </Card>
            )}
          </div>

          {/* Main content - Charts Section với Animation */}
          <div className="lg:col-span-2 space-y-6">
            {/* Loading State */}
            {isUploading && (
              <Card className="animate-pulse">
                <CardContent className="flex flex-col items-center justify-center min-h-[500px]">
                  <Loader2 className="h-16 w-16 mb-4 text-primary animate-spin" />
                  <p className="text-primary font-semibold text-lg mb-2">
                    🤖 AI đang phân tích dữ liệu của bạn...
                  </p>
                  <p className="text-sm text-muted-foreground">
                    Vui lòng chờ trong giây lát
                  </p>
                </CardContent>
              </Card>
            )}

            {/* Biểu đồ chính - Main Chart với animation fade-in */}
            {!isUploading &&
              analysisData &&
              (analysisData.main_chart || analysisData.chart) && (
                <Card className="animate-in fade-in slide-in-from-bottom-4 duration-700 border-l-4 border-l-primary shadow-lg">
                  <CardHeader className="bg-gradient-to-r from-primary/5 to-transparent">
                    <div className="flex items-center justify-between">
                      <div>
                        <CardTitle className="text-xl flex items-center gap-2">
                          <BarChart3 className="h-5 w-5 text-primary" />
                          {(analysisData.main_chart || analysisData.chart)
                            ?.title || "Biểu đồ phân tích chính"}
                        </CardTitle>
                        <CardDescription className="mt-2">
                          📊 Dữ liệu từ:{" "}
                          <span className="font-semibold">
                            {analysisData.filename}
                          </span>
                        </CardDescription>
                      </div>
                      <div className="hidden md:block">
                        <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-semibold bg-primary/10 text-primary">
                          Biểu đồ chính
                        </span>
                      </div>
                    </div>
                  </CardHeader>
                  <CardContent className="pt-6">
                    {renderChart(analysisData.main_chart || analysisData.chart)}

                    {/* Ghi chú chi tiết về biểu đồ */}
                    <div className="mt-6 p-4 bg-gradient-to-r from-blue-50 dark:from-blue-950/20 to-transparent rounded-lg border border-blue-200 dark:border-blue-800">
                      <h4 className="font-semibold text-sm mb-3 flex items-center gap-2 text-blue-700 dark:text-blue-400">
                        <Target className="h-4 w-4" />
                        Chi tiết biểu đồ
                      </h4>
                      <div className="space-y-3 text-sm text-blue-900 dark:text-blue-100">
                        <div className="grid grid-cols-1 gap-3">
                          <div>
                            <p className="font-semibold mb-1">
                              📊 Loại biểu đồ:
                            </p>
                            <p className="pl-4 text-blue-800 dark:text-blue-200">
                              {(analysisData.main_chart || analysisData.chart)
                                ?.type === "bar" &&
                                "Biểu đồ cột - Thích hợp để so sánh giá trị giữa các danh mục"}
                              {(analysisData.main_chart || analysisData.chart)
                                ?.type === "line" &&
                                "Biểu đồ đường - Thể hiện xu hướng biến đổi liên tục"}
                              {(analysisData.main_chart || analysisData.chart)
                                ?.type === "pie" &&
                                "Biểu đồ tròn - Hiển thị tỷ lệ phần trăm của từng phần"}
                            </p>
                          </div>

                          <div>
                            <p className="font-semibold mb-1">
                              📌 Trục ngang (X):
                            </p>
                            <p className="pl-4 text-blue-800 dark:text-blue-200">
                              <strong className="text-primary">
                                {(analysisData.main_chart || analysisData.chart)
                                  ?.x_label || "Danh mục"}
                              </strong>
                              {" - "}Các giá trị được phân nhóm theo{" "}
                              {
                                (analysisData.main_chart || analysisData.chart)
                                  ?.x_field
                              }
                            </p>
                          </div>

                          <div>
                            <p className="font-semibold mb-1">
                              📈 Trục dọc (Y):
                            </p>
                            <p className="pl-4 text-blue-800 dark:text-blue-200">
                              <strong className="text-primary">
                                {(analysisData.main_chart || analysisData.chart)
                                  ?.y_label || "Giá trị"}
                              </strong>
                              {" - "}Đo lường chỉ số{" "}
                              {
                                (analysisData.main_chart || analysisData.chart)
                                  ?.y_field
                              }
                            </p>
                          </div>

                          <div>
                            <p className="font-semibold mb-1">🎯 Mục đích:</p>
                            <p className="pl-4 text-blue-800 dark:text-blue-200">
                              Phân tích phân bố và so sánh{" "}
                              {(
                                analysisData.main_chart || analysisData.chart
                              )?.y_label?.toLowerCase() || "giá trị"}{" "}
                              giữa các{" "}
                              {(
                                analysisData.main_chart || analysisData.chart
                              )?.x_label?.toLowerCase() || "danh mục"}{" "}
                              để xác định điểm mạnh, điểm yếu và cơ hội cải
                              thiện.
                            </p>
                          </div>

                          <div>
                            <p className="font-semibold mb-1">💡 Cách đọc:</p>
                            <p className="pl-4 text-blue-800 dark:text-blue-200">
                              {(analysisData.main_chart || analysisData.chart)
                                ?.type === "bar" &&
                                "Cột càng cao = giá trị càng lớn. So sánh chiều cao các cột để thấy sự chênh lệch."}
                              {(analysisData.main_chart || analysisData.chart)
                                ?.type === "line" &&
                                "Đường đi lên = tăng trưởng, đi xuống = suy giảm. Độ dốc thể hiện tốc độ thay đổi."}
                              {(analysisData.main_chart || analysisData.chart)
                                ?.type === "pie" &&
                                "Phần càng lớn = chiếm tỷ trọng càng cao trong tổng thể."}
                            </p>
                          </div>
                        </div>
                      </div>
                    </div>
                  </CardContent>
                </Card>
              )}

            {/* Biểu đồ xu hướng - Trend Chart với animation delay */}
            {!isUploading && analysisData?.trend_chart && (
              <Card className="animate-in fade-in slide-in-from-bottom-4 duration-700 delay-300 border-l-4 border-l-cyan-500 shadow-lg">
                <CardHeader className="bg-gradient-to-r from-cyan-500/5 to-transparent">
                  <div className="flex items-center justify-between">
                    <div>
                      <CardTitle className="text-xl flex items-center gap-2">
                        <Activity className="h-5 w-5 text-cyan-600" />
                        {analysisData.trend_chart.title ||
                          "Xu hướng biến thiên"}
                      </CardTitle>
                      <CardDescription className="mt-2">
                        {analysisData.trend_chart.has_time_data
                          ? "📅 Phân tích theo thời gian"
                          : "📊 Phân tích xu hướng theo giá trị"}
                      </CardDescription>
                    </div>
                    <div className="hidden md:block">
                      <span className="inline-flex items-center px-3 py-1 rounded-full text-xs font-semibold bg-cyan-500/10 text-cyan-700 dark:text-cyan-400">
                        {analysisData.trend_chart.has_time_data
                          ? "Theo thời gian"
                          : "Xu hướng"}
                      </span>
                    </div>
                  </div>
                </CardHeader>
                <CardContent className="pt-6">
                  {renderChart(analysisData.trend_chart)}

                  {/* Ghi chú chi tiết về biểu đồ xu hướng */}
                  <div className="mt-6 p-4 bg-gradient-to-r from-cyan-50 dark:from-cyan-950/20 to-transparent rounded-lg border border-cyan-200 dark:border-cyan-800">
                    <h4 className="font-semibold text-sm mb-3 flex items-center gap-2 text-cyan-700 dark:text-cyan-400">
                      <Target className="h-4 w-4" />
                      Chi tiết biểu đồ xu hướng
                    </h4>
                    <div className="space-y-3 text-sm text-cyan-900 dark:text-cyan-100">
                      <div className="grid grid-cols-1 gap-3">
                        <div>
                          <p className="font-semibold mb-1">🎯 Mục đích:</p>
                          <p className="pl-4 text-cyan-800 dark:text-cyan-200">
                            {analysisData.trend_chart.has_time_data
                              ? "Phân tích sự biến động của dữ liệu theo thời gian, giúp bạn nhận diện xu hướng tăng/giảm và các mô hình thay đổi."
                              : "Phân tích xu hướng sắp xếp dữ liệu theo giá trị, giúp so sánh và phát hiện điểm bất thường."}
                          </p>
                        </div>

                        <div>
                          <p className="font-semibold mb-1">
                            📌 Trục ngang (X):
                          </p>
                          <p className="pl-4 text-cyan-800 dark:text-cyan-200">
                            <strong className="text-cyan-600 dark:text-cyan-400">
                              {analysisData.trend_chart.x_label || "Thời gian"}
                            </strong>
                            {" - "}
                            {analysisData.trend_chart.has_time_data
                              ? `Trục thời gian theo ${analysisData.trend_chart.x_field}`
                              : `Dữ liệu sắp xếp theo ${analysisData.trend_chart.x_field}`}
                          </p>
                        </div>

                        <div>
                          <p className="font-semibold mb-1">📈 Trục dọc (Y):</p>
                          <p className="pl-4 text-cyan-800 dark:text-cyan-200">
                            <strong className="text-cyan-600 dark:text-cyan-400">
                              {analysisData.trend_chart.y_label || "Giá trị"}
                            </strong>
                            {" - "}Cùng chỉ số với biểu đồ chính (
                            {analysisData.trend_chart.y_field})
                          </p>
                        </div>

                        <div>
                          <p className="font-semibold mb-1">💡 Cách đọc:</p>
                          <p className="pl-4 text-cyan-800 dark:text-cyan-200">
                            {analysisData.trend_chart.has_time_data
                              ? "Quan sát đường/cột biến thiên theo thời gian. Đi lên = tăng trưởng, đi xuống = suy giảm. Chú ý các đỉnh, đáy và chu kỳ lặp lại."
                              : "So sánh các giá trị được sắp xếp để tìm ra top cao/thấp nhất và khoảng cách giữa các điểm dữ liệu."}
                          </p>
                        </div>
                      </div>
                    </div>
                  </div>
                </CardContent>
              </Card>
            )}

            {/* Empty State khi chưa có data */}
            {!isUploading && !analysisData && (
              <Card className="border-2 border-dashed">
                <CardContent className="flex flex-col items-center justify-center min-h-[500px] text-center p-12">
                  <div className="animate-in fade-in zoom-in duration-500">
                    <BarChart3 className="h-20 w-20 mx-auto mb-6 text-muted-foreground/50" />
                    <h3 className="text-xl font-semibold mb-3 text-foreground">
                      Chưa có biểu đồ để hiển thị
                    </h3>
                    <p className="text-muted-foreground max-w-md mb-6 leading-relaxed">
                      Hãy tải lên file dữ liệu mới hoặc chọn một phân tích đã
                      lưu từ danh sách bên trái để xem biểu đồ chi tiết.
                    </p>
                    <div className="flex gap-4 justify-center text-sm text-muted-foreground">
                      <div className="flex items-center gap-2">
                        <Upload className="h-4 w-4" />
                        <span>Tải file mới</span>
                      </div>
                      <span className="text-muted-foreground/50">hoặc</span>
                      <div className="flex items-center gap-2">
                        <FileText className="h-4 w-4" />
                        <span>Chọn dữ liệu cũ</span>
                      </div>
                    </div>
                  </div>
                </CardContent>
              </Card>
            )}
          </div>
        </div>
      </main>
    </div>
  );
};

export default DataAnalysis;
