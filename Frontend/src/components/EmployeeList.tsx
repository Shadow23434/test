import { Card, CardContent, CardDescription, CardHeader, CardTitle } from "@/components/ui/card";
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from "@/components/ui/table";
import { Button } from "@/components/ui/button";
import { Badge } from "@/components/ui/badge";
import { Loader2, Trash2, Edit } from "lucide-react";
import { Employee } from "@/services/employee.service";

interface EmployeeListProps {
    employees: Employee[];
    loading: boolean;
    error: string | null;
    onDelete: (id: string) => void;
    onEdit: (employee: Employee) => void;
    onRetry: () => void;
}

const getPlatformName = (platform: number) => {
    return platform === 1 ? "Telegram" : "Zalo";
};

export default function EmployeeList({ employees, loading, error, onDelete, onEdit, onRetry }: EmployeeListProps) {
    return (
        <Card>
            <CardHeader>
                <div className="flex items-center justify-between">
                    <CardTitle>Employees</CardTitle>
                    <CardDescription>
                        {employees.length > 0 && `${employees.length} employee(s)`}
                    </CardDescription>
                </div>
            </CardHeader>
            <CardContent>
                {loading ? (
                    <div className="flex items-center justify-center py-8">
                        <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
                        <span className="ml-2 text-muted-foreground">Đang tải employees...</span>
                    </div>
                ) : error ? (
                    <div className="flex flex-col items-center justify-center py-8">
                        <p className="text-destructive mb-4">{error}</p>
                        <Button onClick={onRetry} variant="outline">
                            Thử lại
                        </Button>
                    </div>
                ) : employees.length === 0 ? (
                    <div className="flex flex-col items-center justify-center py-8">
                        <p className="text-muted-foreground mb-4">Chưa có employees nào</p>
                        <p className="text-sm text-muted-foreground">Thêm employee mới ở form bên dưới</p>
                    </div>
                ) : (
                    <Table>
                        <TableHeader>
                            <TableRow>
                                <TableHead>Name</TableHead>
                                <TableHead>Platform</TableHead>
                                <TableHead>Platform UID</TableHead>
                                <TableHead className="w-24">Actions</TableHead>
                            </TableRow>
                        </TableHeader>
                        <TableBody>
                            {employees.map((employee) => (
                                <TableRow key={employee.id}>
                                    <TableCell className="font-medium">{employee.name}</TableCell>
                                    <TableCell>
                                        <Badge variant="outline">
                                            {getPlatformName(employee.platform)}
                                        </Badge>
                                    </TableCell>
                                    <TableCell className="text-muted-foreground">{employee.uid_platform}</TableCell>
                                    <TableCell>
                                        <div className="flex gap-2">
                                            <Button
                                                variant="ghost"
                                                size="icon"
                                                onClick={() => onEdit(employee)}
                                            >
                                                <Edit className="h-4 w-4" />
                                            </Button>
                                            <Button
                                                variant="ghost"
                                                size="icon"
                                                onClick={() => onDelete(employee.id)}
                                            >
                                                <Trash2 className="h-4 w-4" />
                                            </Button>
                                        </div>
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
