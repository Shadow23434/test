import { useEffect, useState } from "react";
import {
    Table,
    TableBody,
    TableCell,
    TableHead,
    TableHeader,
    TableRow,
} from "@/components/ui/table";
import { Card, CardContent, CardHeader, CardTitle, CardDescription } from "@/components/ui/card";
import { Badge } from "@/components/ui/badge";
import { Button } from "@/components/ui/button";
import { Loader2, RefreshCw } from "lucide-react";
import { requestService, Request } from "@/services/request.service";
import { format } from "date-fns";
import { Employee } from "@/services/employee.service";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { PaginationCustom } from "@/components/ui/pagination-custom";

interface RequestsProps {
    employees: Employee[];
}

const Requests = ({ employees }: RequestsProps) => {
    const [requests, setRequests] = useState<Request[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [filterDate, setFilterDate] = useState<string>("");
    const [filterEmployee, setFilterEmployee] = useState<string>("all");

    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const ITEMS_PER_PAGE = 10;

    const fetchRequests = async () => {
        try {
            setLoading(true);
            setError(null);
            const { data, pagination } = await requestService.getRequests({
                page: currentPage,
                limit: ITEMS_PER_PAGE,
                employeeId: filterEmployee,
                date: filterDate
            });
            setRequests(data);
            setTotalPages(pagination.totalPages);
        } catch (err: any) {
            setError(err.response?.data?.message || "Failed to load requests");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchRequests();
    }, [currentPage, filterEmployee, filterDate]);

    return (
        <Card>
            <CardHeader>
                <div className="flex flex-col gap-4">
                    <div className="flex items-center justify-between">
                        <div>
                            <CardTitle>Requests History</CardTitle>
                            <CardDescription>History of reminders sent to employees</CardDescription>
                        </div>
                        <Button variant="outline" size="icon" onClick={fetchRequests}>
                            <RefreshCw className="h-4 w-4" />
                        </Button>
                    </div>
                    <div className="flex gap-2">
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
                        {(filterDate || filterEmployee !== "all") && (
                            <Button
                                variant="ghost"
                                onClick={() => {
                                    setFilterDate("");
                                    setFilterEmployee("all");
                                    setCurrentPage(1);
                                }}
                            >
                                Clear Filters
                            </Button>
                        )}
                    </div>
                </div>
            </CardHeader>
            <CardContent>
                {loading ? (
                    <div className="flex items-center justify-center py-8">
                        <Loader2 className="h-8 w-8 animate-spin text-muted-foreground" />
                    </div>
                ) : error ? (
                    <div className="text-center text-destructive py-8">{error}</div>
                ) : requests.length === 0 ? (
                    <div className="text-center text-muted-foreground py-8">No requests found</div>
                ) : (
                    <>
                        <Table>
                            <TableHeader>
                                <TableRow>
                                    <TableHead>Task</TableHead>
                                    <TableHead>Employee</TableHead>
                                    <TableHead>Description</TableHead>
                                    <TableHead>Sent At</TableHead>
                                </TableRow>
                            </TableHeader>
                            <TableBody>
                                {requests.map((req) => (
                                    <TableRow key={req.id}>
                                        <TableCell className="font-medium">{req.task_description || "Unknown Task"}</TableCell>
                                        <TableCell>{req.employee_name || "Unknown Employee"}</TableCell>
                                        <TableCell className="max-w-md truncate" title={req.description}>
                                            {req.description}
                                        </TableCell>
                                        <TableCell>
                                            {format(new Date(req.created_at), "dd/MM/yyyy HH:mm")}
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
        </Card>
    );
};

export default Requests;
