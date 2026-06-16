import { useState, useEffect } from "react";
import Navbar from "@/components/Navbar";
import PlatformConnectDialog from "@/components/PlatformConnectDialog";
import TaskList from "@/components/TaskList";
import EmployeeList from "@/components/EmployeeList";
import EmployeeForm from "@/components/EmployeeForm";
import BotConfigForm from "@/components/BotConfigForm";
import { Tabs, TabsContent, TabsList, TabsTrigger } from "@/components/ui/tabs";
import { Button } from "@/components/ui/button";
import { Input } from "@/components/ui/input";
import { Label } from "@/components/ui/label";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { Link } from "lucide-react";
import { toast } from "sonner";
import { taskService, Task } from "@/services/task.service";
import { authService } from "@/services/auth.service";
import { employeeService, Employee } from "@/services/employee.service";
import { Dialog, DialogContent, DialogHeader, DialogTitle, DialogFooter } from "@/components/ui/dialog";
import Requests from "./Requests";
import Responses from "./Responses";
import { botConfigService, BotConfig } from "@/services/botConfig.service";
import { PaginationCustom } from "@/components/ui/pagination-custom";

const Tasks = () => {
  const [tasks, setTasks] = useState<Task[]>([]);
  const [selectedTasks, setSelectedTasks] = useState<string[]>([]);
  const [employees, setEmployees] = useState<Employee[]>([]);
  const [openPlatformDialog, setOpenPlatformDialog] = useState(false);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [userId, setUserId] = useState<string | null>(null);

  // Employee-specific states
  const [loadingEmployees, setLoadingEmployees] = useState(false);
  const [employeesError, setEmployeesError] = useState<string | null>(null);
  const [editingEmployee, setEditingEmployee] = useState<Employee | null>(null);

  // Edit Task states
  const [editingTask, setEditingTask] = useState<Task | null>(null);
  const [openEditDialog, setOpenEditDialog] = useState(false);
  const [editForm, setEditForm] = useState({
    description: "",
    priority: "",
    assignee: "",
  });

  // Filter states
  const [filterDate, setFilterDate] = useState<string>("");
  const [filterEmployee, setFilterEmployee] = useState<string>("all");
  const [filterPriority, setFilterPriority] = useState<string>("all");

  // Bot config states
  const [botConfig, setBotConfig] = useState<BotConfig>({
    telegram: { bot_token: "", webhook_secret: "" },
    zalo: { bot_token: "", webhook_secret: "" },
  });
  const [savingBotConfig, setSavingBotConfig] = useState(false);

  // Pagination state
  const [currentPage, setCurrentPage] = useState(1);
  const [totalPages, setTotalPages] = useState(1);
  const ITEMS_PER_PAGE = 10;

  // Fetch userId và tasks khi component mount
  useEffect(() => {
    const fetchUserId = async () => {
      try {
        const profile = await authService.getProfile();
        if (profile?.userId) {
          setUserId(profile.userId);
          return profile.userId;
        }
      } catch (err) {
        console.error("Error fetching user profile:", err);
        setError("Không thể lấy thông tin user");
      }
      return null;
    };

    const init = async () => {
      const uid = await fetchUserId();
      if (uid) {
        fetchTasks(uid);
      }
    };
    init();
  }, []);

  useEffect(() => {
    if (userId) {
      fetchTasks(userId);
    }
  }, [currentPage, filterPriority, filterEmployee, filterDate]);

  // Fetch employees và bot config khi userId thay đổi
  useEffect(() => {
    if (userId) {
      fetchEmployees();
      fetchBotConfig();
    }
  }, [userId]);

  const fetchTasks = async (uid: string) => {
    try {
      setLoading(true);
      setError(null);
      const { tasks: data, pagination } = await taskService.getTasks({
        userId: uid,
        page: currentPage,
        limit: ITEMS_PER_PAGE,
        priority: filterPriority,
        assignee: filterEmployee,
        date: filterDate
      });
      setTasks(data);
      setTotalPages(pagination.totalPages);
    } catch (err: any) {
      console.error("Error fetching tasks:", err);
      setError(err.response?.data?.message || "Không thể tải danh sách tasks");
      toast.error("Không thể tải danh sách tasks");
    } finally {
      setLoading(false);
    }
  };

  const fetchEmployees = async () => {
    if (!userId) return;
    try {
      setLoadingEmployees(true);
      setEmployeesError(null);
      const data = await employeeService.getEmployees();
      setEmployees(data);
    } catch (err: any) {
      console.error("Error fetching employees:", err);
      setEmployeesError(err.response?.data?.message || "Không thể tải danh sách employees");
    } finally {
      setLoadingEmployees(false);
    }
  };

  const fetchBotConfig = async () => {
    try {
      const config = await botConfigService.getBotConfig();
      setBotConfig(config);
    } catch (err) {
      console.error("Error fetching bot config:", err);
    }
  };

  const handleSaveBotConfig = async () => {
    try {
      setSavingBotConfig(true);
      await botConfigService.updateBotConfig(botConfig);
      toast.success("Bot configuration saved successfully");
    } catch (err: any) {
      console.error("Error saving bot config:", err);
      toast.error("Failed to save bot configuration");
    } finally {
      setSavingBotConfig(false);
    }
  };

  const handleDeleteEmployee = async (id: string) => {
    if (!confirm("Bạn có chắc chắn muốn xóa employee này?")) {
      return;
    }

    try {
      await employeeService.deleteEmployee(id);
      toast.success("Xóa employee thành công");
      fetchEmployees();
    } catch (err: any) {
      console.error("Error deleting employee:", err);
      toast.error(err.response?.data?.message || "Không thể xóa employee");
    }
  };

  const handleEditEmployee = (employee: Employee) => {
    setEditingEmployee(employee);
  };

  const handleCancelEditEmployee = () => {
    setEditingEmployee(null);
  };

  const handleEmployeeSaved = () => {
    fetchEmployees();
    setEditingEmployee(null);
  };

  const handleTaskSelect = (taskId: string) => {
    setSelectedTasks(prev =>
      prev.includes(taskId) ? prev.filter(id => id !== taskId) : [...prev, taskId]
    );
  };

  const handleSendReminders = async () => {
    if (selectedTasks.length === 0) {
      toast.error("Please select at least one task");
      return;
    }
    if (!userId) return;

    try {
      const result = await taskService.sendReminders(userId, selectedTasks);
      const sentCount = result.results.filter((r: any) => r.status === 'sent').length;
      const failedCount = result.results.filter((r: any) => r.status === 'failed').length;
      const skippedCount = result.results.filter((r: any) => r.status === 'skipped').length;

      if (sentCount > 0) {
        toast.success(`Sent ${sentCount} reminders successfully`);
      }
      if (failedCount > 0) {
        toast.error(`Failed to send ${failedCount} reminders`);
      }
      if (skippedCount > 0) {
        toast.info(`${skippedCount} tasks skipped (no linked employee)`);
      }

      setSelectedTasks([]);
    } catch (err) {
      console.error("Error sending reminders:", err);
      toast.error("Failed to send reminders");
    }
  };

  const handleEditClick = (task: Task) => {
    setEditingTask(task);
    setEditForm({
      description: task.description,
      priority: task.priority,
      assignee: task.assignee,
    });
    setOpenEditDialog(true);
  };

  const handleUpdateTask = async () => {
    if (!userId || !editingTask) return;
    try {
      await taskService.updateTask(userId, editingTask.task_id, editForm);
      toast.success("Task updated successfully");
      setOpenEditDialog(false);

      // Refresh tasks
      fetchTasks(userId);
    } catch (err: any) {
      console.error("Error updating task:", err);
      toast.error("Failed to update task");
    }
  };

  const handleSyncComplete = async (newTasks: any[]) => {
    // Refresh tasks completely to ensure pagination is correct
    if (userId) {
      fetchTasks(userId);
      toast.success("Đã đồng bộ tasks");
    }
  };

  const handleRetryTasks = async () => {
    if (userId) {
      fetchTasks(userId);
    }
  };

  return (
    <div className="min-h-screen bg-background">
      <Navbar />

      <main className="container mx-auto px-4 py-8">
        <div className="mb-8 flex items-center justify-between">
          <div>
            <h1 className="text-3xl font-bold mb-2">Task Management</h1>
            <p className="text-muted-foreground">Manage tasks and employee assignments</p>
          </div>
          <Button onClick={() => setOpenPlatformDialog(true)} className="gap-2">
            <Link className="h-4 w-4" />
            Connect Platform
          </Button>
        </div>

        <Tabs defaultValue="tasks" className="space-y-6">
          <TabsList>
            <TabsTrigger value="tasks">Task List</TabsTrigger>
            <TabsTrigger value="employees">Employee Config</TabsTrigger>
            <TabsTrigger value="bot-config">Bot Config</TabsTrigger>
            <TabsTrigger value="requests">Requests</TabsTrigger>
            <TabsTrigger value="responses">Responses</TabsTrigger>
          </TabsList>

          <TabsContent value="tasks" className="space-y-4">
            <div className="flex gap-2 mb-4">
              <Input
                type="date"
                value={filterDate}
                onChange={(e) => {
                  setFilterDate(e.target.value);
                  setCurrentPage(1);
                }}
                className="w-[150px]"
              />
              <Select value={filterEmployee} onValueChange={(val) => {
                setFilterEmployee(val);
                setCurrentPage(1);
              }}>
                <SelectTrigger className="w-[200px]">
                  <SelectValue placeholder="Filter by Employee" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">All Employees</SelectItem>
                  {employees.map((emp) => (
                    <SelectItem key={emp.id} value={emp.id}>
                      {emp.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
              <Select value={filterPriority} onValueChange={(val) => {
                setFilterPriority(val);
                setCurrentPage(1);
              }}>
                <SelectTrigger className="w-[150px]">
                  <SelectValue placeholder="Filter by Priority" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="all">All Priorities</SelectItem>
                  <SelectItem value="high">High</SelectItem>
                  <SelectItem value="medium">Medium</SelectItem>
                  <SelectItem value="low">Low</SelectItem>
                </SelectContent>
              </Select>
              {(filterDate || filterEmployee !== "all" || filterPriority !== "all") && (
                <Button
                  variant="ghost"
                  onClick={() => {
                    setFilterDate("");
                    setFilterEmployee("all");
                    setFilterPriority("all");
                  }}
                >
                  Clear Filters
                </Button>
              )}
            </div>

            <TaskList
              tasks={tasks}
              employees={employees}
              selectedTasks={selectedTasks}
              loading={loading}
              error={error}
              onTaskSelect={handleTaskSelect}
              onSendReminders={handleSendReminders}
              onEditTask={handleEditClick}
              onRetry={handleRetryTasks}
              onConnectPlatform={() => setOpenPlatformDialog(true)}
            />
            <PaginationCustom
              currentPage={currentPage}
              totalPages={totalPages}
              onPageChange={setCurrentPage}
            />
          </TabsContent>

          <TabsContent value="employees" className="space-y-4">
            <EmployeeList
              employees={employees}
              loading={loadingEmployees}
              error={employeesError}
              onDelete={handleDeleteEmployee}
              onEdit={handleEditEmployee}
              onRetry={fetchEmployees}
            />
            <EmployeeForm
              botConfig={botConfig}
              initialData={editingEmployee}
              onEmployeeCreated={handleEmployeeSaved}
              onCancelEdit={handleCancelEditEmployee}
            />
          </TabsContent>

          <TabsContent value="bot-config" className="space-y-4">
            <BotConfigForm
              botConfig={botConfig}
              userId={userId}
              saving={savingBotConfig}
              onChange={setBotConfig}
              onSave={handleSaveBotConfig}
            />
          </TabsContent>

          <TabsContent value="requests" className="space-y-4">
            <Requests employees={employees} />
          </TabsContent>

          <TabsContent value="responses" className="space-y-4">
            <Responses employees={employees} />
          </TabsContent>
        </Tabs>
      </main>

      <PlatformConnectDialog
        open={openPlatformDialog}
        onOpenChange={setOpenPlatformDialog}
        onSyncComplete={handleSyncComplete}
      />

      <Dialog open={openEditDialog} onOpenChange={setOpenEditDialog}>
        <DialogContent>
          <DialogHeader>
            <DialogTitle>Edit Task</DialogTitle>
          </DialogHeader>
          <div className="space-y-4 py-4">
            <div className="space-y-2">
              <Label htmlFor="edit-desc">Description</Label>
              <Input
                id="edit-desc"
                value={editForm.description}
                onChange={(e) => setEditForm({ ...editForm, description: e.target.value })}
              />
            </div>
            <div className="space-y-2">
              <Label htmlFor="edit-priority">Priority</Label>
              <Select
                value={editForm.priority}
                onValueChange={(value) => setEditForm({ ...editForm, priority: value })}
              >
                <SelectTrigger id="edit-priority">
                  <SelectValue placeholder="Select priority" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="high">High</SelectItem>
                  <SelectItem value="medium">Medium</SelectItem>
                  <SelectItem value="low">Low</SelectItem>
                </SelectContent>
              </Select>
            </div>
            <div className="space-y-2">
              <Label htmlFor="edit-assignee">Assignee</Label>
              <Select
                value={editForm.assignee}
                onValueChange={(value) => setEditForm({ ...editForm, assignee: value })}
              >
                <SelectTrigger id="edit-assignee">
                  <SelectValue placeholder="Select assignee" />
                </SelectTrigger>
                <SelectContent>
                  <SelectItem value="Unassigned">Unassigned</SelectItem>
                  {employees.map((emp) => (
                    <SelectItem key={emp.id} value={emp.id}>
                      {emp.name}
                    </SelectItem>
                  ))}
                </SelectContent>
              </Select>
            </div>
          </div>
          <DialogFooter>
            <Button variant="outline" onClick={() => setOpenEditDialog(false)}>
              Cancel
            </Button>
            <Button onClick={handleUpdateTask}>Save Changes</Button>
          </DialogFooter>
        </DialogContent>
      </Dialog>
    </div>
  );
};

export default Tasks;
