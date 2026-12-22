Bank Management System (Apache NetBeans + MySQL JDBC + FlatLaf)
================================================================
1. Open MySQL Workbench / CLI and run bank_bms.sql.
2. Open this folder in Apache NetBeans (File -> Open Project).
3. Right-click Libraries -> Add JAR/Folder... and add:
   - mysql-connector-j-<version>.jar
   - flatlaf-<version>.jar
4. Update DB_USER and DB_PASSWORD in src/bms/db/DBConnection.java.
5. Run the project (F6) or right-click bms/ui/LoginFrame.java -> Run File.

Sample Logins:
- Admin:    admin  / admin123
- Customer: kamal  / pass123
- Customer: nimali / pass123
