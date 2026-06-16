import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Checkbox } from "@/components/ui/checkbox";
import { Loader2, Send, Edit, Link } from "lucide-react";
import { Task } from "@/services/task.service";
import { Employee } from "@/services/employee.service";

interface TaskListProps {
    tasks: Task[];
    employees: Employee[];
    selectedTasks: string[];
    loading: boolean;
    error: string | null;
    onTaskSelect: (taskId: string) => void;
    onSendReminders: () => void;
    onEditTask: (task: Task) => void;
    onRetry: () => void;
    onConnectPlatform: () => void;
}

const getPriorityColor = (priority: string) => {
    const baseClasses = "w-[100px] justify-center text-center";
    switch (priority) {
        case "high":
            return `${baseClasses} bg-red-500 text-white hover:bg-red-600`;
        case "medium":
            return `${baseClasses} bg-yellow-500 text-white hover:bg-yellow-600`;
        case "low":
            return `${baseClasses} bg-gray-500 text-white hover:bg-gray-600`;
        default:
            return `${baseClasses} bg-muted text-muted-foreground`;
    }
};

export default function TaskList({
    tasks,
    employees,
    selectedTasks,
    loading,
    error,
    onTaskSelect,
    onSendReminders,
    onEditTask,
    onRetry,
    onConnectPlatform
}: TaskListProps) {
    return (
        <Card>
            <CardHeader>
                <div className="flex items-center justify-between">
                    <div>
                        <CardTitle>Tasks</CardTitle>
                        <CardDescription>
                            {selectedTasks.length > 0 && `${selectedTasks.length} task(s) selected`}
                        </CardDescription>
                    </div>
                    <Button
                        onClick={onSendReminders}
                        disabled={selectedTasks.length === 0}
                        className="gap-2"
                    >
                        <Send className="h-4 w-4" />
                        Send Reminders
                    </Button>
                </div>
            </CardHeader>
            <CardContent>
                {loading ? (
                    <div className="flex items-center justify-center py-8">
                        <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
                        <span className="ml-2 text-muted-foreground">Đang tải tasks...</span>
                    </div>
                ) : error ? (
                    <div className="flex flex-col items-center justify-center py-8">
                        <p className="text-destructive mb-4">{error}</p>
                        <Button onClick={onRetry} variant="outline">
                            Thử lại
                        </Button>
                    </div>
                ) : tasks.length === 0 ? (
                    <div className="flex flex-col items-center justify-center py-8">
                        <p className="text-muted-foreground mb-4">Chưa có tasks nào</p>
                        <Button
                            onClick={onConnectPlatform}
                            variant="outline"
                            className="gap-2"
                        >
                            <Link className="h-4 w-4" />
                            Kết nối Platform để sync tasks
                        </Button>
                    </div>
                ) : (
                    <Table>
                        <TableHeader>
                            <TableRow>
                                <TableHead className="w-12">Select</TableHead>
                                <TableHead>Description</TableHead>
                                <TableHead>Priority</TableHead>
                                <TableHead>Assignee</TableHead>
                                <TableHead className="w-12">Actions</TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {tasks.map((task) => (
                                <TableRow key={task.task_id}>
                                    <TableCell>
                                        <Checkbox
                                            checked={selectedTasks.includes(task.task_id)}
                                            onCheckedChange={() => onTaskSelect(task.task_id)}
                                        />
                                    </TableCell>
                                    <TableCell className="font-medium">{task.description}</TableCell>
                                    <TableCell>
                                        <Badge className={getPriorityColor(task.priority)}>
                                            {task.priority}
                                        </Badge>
                                    </TableCell>
                                    <TableCell>
                                        {employees.find(e => e.id === task.assignee)?.name || task.assignee}
                                    </TableCell>
                                    <TableCell>
                                        <Button
                                            variant="ghost"
                                            size="icon"
                                            onClick={() => onEditTask(task)}
                                        >
                                            <Edit className="h-4 w-4" />
                                        </Button>
                                    </TableCell>
                                </TableRow>
                            ))}
                        </TableBody>
                    </Table>
                )}
            </CardContent>
        </Card>
    );
}
