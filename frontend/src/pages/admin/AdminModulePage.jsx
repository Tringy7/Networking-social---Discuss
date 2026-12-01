import { AdminEmptyState, AdminPageHeader } from '../../components/admin/AdminUI.jsx';
import { Table, TableBody, TableCell, TableHead, TableHeader, TableRow } from '../../components/ui/table';

export default function AdminModulePage({ module }) {
  return (
    <div className="admin-page">
      <AdminPageHeader title={module.label} />
      <section className="admin-surface admin-data-scroll" aria-label={module.label}>
        <Table className="admin-data-table">
          <TableHeader>
            <TableRow>{module.columns.map(label => <TableHead key={label} scope="col">{label}</TableHead>)}</TableRow>
          </TableHeader>
          <TableBody>
            <TableRow>
              <TableCell colSpan={module.columns.length}>
                <AdminEmptyState title="Đang chờ kết nối dữ liệu" description="Trang sẽ hiển thị dữ liệu khi API quản trị được kết nối." />
              </TableCell>
            </TableRow>
          </TableBody>
        </Table>
      </section>
    </div>
  );
}
