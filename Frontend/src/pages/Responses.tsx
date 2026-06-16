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
import { Loader2, RefreshCw, MessageSquare } from "lucide-react";
import { responseService, Response } from "@/services/response.service";
import { format } from "date-fns";
import { Employee } from "@/services/employee.service";
import { Input } from "@/components/ui/input";
import { Select, SelectContent, SelectItem, SelectTrigger, SelectValue } from "@/components/ui/select";
import { PaginationCustom } from "@/components/ui/pagination-custom";

interface ResponsesProps {
    employees: Employee[];
}

const Responses = ({ employees }: ResponsesProps) => {
    const [responses, setResponses] = useState<Response[]>([]);
    const [loading, setLoading] = useState(true);
    const [error, setError] = useState<string | null>(null);
    const [filterDate, setFilterDate] = useState<string>("");
    const [filterEmployee, setFilterEmployee] = useState<string>("all");

    const [currentPage, setCurrentPage] = useState(1);
    const [totalPages, setTotalPages] = useState(1);
    const ITEMS_PER_PAGE = 10;

    const fetchResponses = async () => {
        try {
            setLoading(true);
            setError(null);
            const { data, pagination } = await responseService.getResponses({
                page: currentPage,
                limit: ITEMS_PER_PAGE,
                employeeId: filterEmployee,
                date: filterDate
            });
            setResponses(data);
            setTotalPages(pagination.totalPages);
        } catch (err: any) {
            setError(err.response?.data?.message || "Failed to load responses");
        } finally {
            setLoading(false);
        }
    };

    useEffect(() => {
        fetchResponses();
    }, [currentPage, filterEmployee, filterDate]);

    const getPlatformBadge = (platform?: number) => {
        if (platform === 1) return <Badge className="bg-blue-500">Telegram</Badge>;
        if (platform === 2) return <Badge className="bg-blue-600">Zalo</Badge>;
        return <Badge variant="outline">Unknown</Badge>;
    };

    return (
        <Card>
            <CardHeader>
                <div className="flex flex-col gap-4">
                    <div className="flex items-center justify-between">
                        <div>
                            <CardTitle>Employee Responses</CardTitle>
                            <CardDescription>Replies from employees via Telegram/Zalo</CardDescription>
                        </div>
                        <Button variant="outline" size="icon" onClick={fetchResponses}>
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
                ) : responses.length === 0 ? (
                    <div className="flex flex-col items-center justify-center py-8 text-muted-foreground">
                        <MessageSquare className="h-12 w-12 mb-4 opacity-20" />
                        <p>No responses received yet</p>
                    </div>
                ) : (
                    <>
                        <Table>
                            <TableHeader>
                                <TableRow>
                                    <TableHead>Employee</TableHead>
                                    <TableHead>Related Task</TableHead>
                                    <TableHead>Response</TableHead>
                                    <TableHead>Platform</TableHead>
                                    <TableHead>Received At</TableHead>
                                </TableRow>
                            </TableHeader>
                            <TableBody>
                                {responses.map((res) => (
                                    <TableRow key={res.id}>
                                        <TableCell className="font-medium">{res.employee_name || "Unknown"}</TableCell>
                                        <TableCell className="text-muted-foreground text-sm">
                                            {res.task_description || "N/A"}
                                        </TableCell>
                                        <TableCell className="max-w-md">
                                            <div className="p-2 bg-muted/50 rounded-md text-sm">
                                                {res.description}
                                            </div>
                                        </TableCell>
                                        <TableCell>{getPlatformBadge(res.platform)}</TableCell>
                                        <TableCell>
                                            {format(new Date(res.created_at), "dd/MM/yyyy HH:mm")}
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

export default Responses;
