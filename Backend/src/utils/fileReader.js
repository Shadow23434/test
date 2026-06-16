import ExcelJS from "exceljs";

export const readExcelFile = async (filePath) => {
  const workbook = new ExcelJS.Workbook();
  await workbook.xlsx.readFile(filePath);
  const worksheet = workbook.worksheets[0];

  const headers = [];
  const rows = [];

  worksheet.eachRow((row, rowNumber) => {
    const values = row.values.slice(1); // bỏ cột 0 (index 1-based)
    if (rowNumber === 1) {
      headers.push(...values);
    } else {
      const rowObj = {};
      headers.forEach((header, i) => {
        rowObj[header] = values[i] || null;
      });
      rows.push(rowObj);
    }
  });

  return rows;
};
