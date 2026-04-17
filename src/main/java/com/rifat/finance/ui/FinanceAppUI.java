package com.rifat.finance.ui;

import com.rifat.finance.dao.UserDAO;
import com.rifat.finance.dao.TransactionDAO;
import com.rifat.finance.export.CSVExporter;
import com.rifat.finance.model.Transaction;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

public class FinanceAppUI extends JFrame {

    private final UserDAO userDAO;
    private final TransactionDAO txDAO;
    private final String currentUser;

    private JLabel totalIncomeLbl;
    private JLabel totalExpenseLbl;
    private JLabel balanceLbl;

    private final DefaultTableModel tableModel;
    private final JTable table;

    public FinanceAppUI(UserDAO userDAO, TransactionDAO txDAO, String currentUser) {

        super("Finance Tracker - Logged in as: " + currentUser);

        this.userDAO = userDAO;
        this.txDAO = txDAO;
        this.currentUser = currentUser;

        setSize(950, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10,10));

        getContentPane().setBackground(new Color(240,240,240));

        // ================= TABLE =================

        tableModel = new DefaultTableModel(
                new String[]{"ID","Date","Type","Category","Amount","Description"},0
        ){
            @Override
            public boolean isCellEditable(int row,int column){
                return false;
            }
        };

        table = new JTable(tableModel);
        table.setRowHeight(28);
        table.setFont(new Font("Segoe UI",Font.PLAIN,14));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI",Font.BOLD,14));
        header.setBackground(new Color(30,144,255));
        header.setForeground(Color.WHITE);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        add(scrollPane,BorderLayout.CENTER);

        // ================= TOOLBAR =================

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.LEFT,10,10));
        toolbar.setBackground(Color.WHITE);

        JButton addBtn = createButton("Add",new Color(76,175,80));
        JButton editBtn = createButton("Edit",new Color(33,150,243));
        JButton delBtn = createButton("Delete",new Color(244,67,54));
        JButton refreshBtn = createButton("Refresh",new Color(255,152,0));
        JButton exportBtn = createButton("Export CSV",new Color(121,85,72));
        JButton logoutBtn = createButton("Logout",Color.DARK_GRAY);

        JButton dateFilterBtn = createButton("Date Filter", new Color(155,89,182));
        JButton resetBtn = createButton("Reset", new Color(96,125,139));

        toolbar.add(addBtn);
        toolbar.add(editBtn);
        toolbar.add(delBtn);
        toolbar.add(refreshBtn);
        toolbar.add(dateFilterBtn);
        toolbar.add(resetBtn);
        toolbar.add(exportBtn);
        toolbar.add(Box.createHorizontalStrut(40));
        toolbar.add(logoutBtn);

        add(toolbar,BorderLayout.NORTH);

        addBtn.addActionListener(e->onAdd());
        editBtn.addActionListener(e->onEdit());
        delBtn.addActionListener(e->onDelete());
        refreshBtn.addActionListener(e->refreshTable());
        exportBtn.addActionListener(e->onExport());
        logoutBtn.addActionListener(e->onLogout());

        dateFilterBtn.addActionListener(e->onDateFilter());
        resetBtn.addActionListener(e->refreshTable());

        // ================= SUMMARY PANEL =================

        JPanel summaryPanel = new JPanel(new GridLayout(1,3,15,10));
        summaryPanel.setBorder(BorderFactory.createEmptyBorder(10,20,10,20));
        summaryPanel.setBackground(new Color(240,240,240));

        totalIncomeLbl = createSummaryCard("Total Income",new Color(46,204,113));
        totalExpenseLbl = createSummaryCard("Total Expense",new Color(231,76,60));
        balanceLbl = createSummaryCard("Balance",new Color(52,152,219));

        summaryPanel.add(totalIncomeLbl);
        summaryPanel.add(totalExpenseLbl);
        summaryPanel.add(balanceLbl);

        add(summaryPanel,BorderLayout.SOUTH);

        refreshTable();
    }


    private JButton createButton(String text,Color color){
        JButton btn = new JButton(text);
        btn.setFocusPainted(false);
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI",Font.BOLD,13));
        return btn;
    }


    private JLabel createSummaryCard(String title,Color color){

        JLabel lbl = new JLabel(title+" : 0.00",SwingConstants.CENTER);

        lbl.setFont(new Font("Segoe UI",Font.BOLD,16));
        lbl.setOpaque(true);
        lbl.setBackground(Color.WHITE);
        lbl.setForeground(color);
        lbl.setBorder(BorderFactory.createLineBorder(color,2));

        return lbl;
    }

    // ================= DATE FILTER =================

    private void onDateFilter(){

        String start = JOptionPane.showInputDialog(
                this,
                "Start Date (YYYY-MM-DD)"
        );

        String end = JOptionPane.showInputDialog(
                this,
                "End Date (YYYY-MM-DD)"
        );

        if(start == null || end == null) return;

        try{

            LocalDate startDate = LocalDate.parse(start);
            LocalDate endDate = LocalDate.parse(end);

            List<Transaction> all = txDAO.findAll();

            tableModel.setRowCount(0);

            double totalIncome = 0;
            double totalExpense = 0;

            for(Transaction t : all){

                if(!t.getUsername().equals(currentUser)) continue;

                if(!t.getDate().isBefore(startDate) &&
                        !t.getDate().isAfter(endDate)){

                    tableModel.addRow(new Object[]{
                            t.getId(),
                            t.getDate(),
                            t.getType(),
                            t.getCategory(),
                            t.getAmount(),
                            t.getDescription()
                    });

                    if(t.getType()==Transaction.Type.INCOME)
                        totalIncome += t.getAmount().doubleValue();
                    else
                        totalExpense += t.getAmount().doubleValue();
                }
            }

            double balance = totalIncome - totalExpense;

            totalIncomeLbl.setText("Total Income : "+totalIncome);
            totalExpenseLbl.setText("Total Expense : "+totalExpense);
            balanceLbl.setText("Balance : "+balance);

        }catch(Exception ex){
            showError(ex);
        }
    }


    private void onAdd(){

        TransactionDialog dlg = new TransactionDialog(this,currentUser);
        dlg.setFields(java.time.LocalDate.now().toString(),Transaction.Type.EXPENSE,"General","0.00","");
        dlg.setVisible(true);

        if(!dlg.isSaved()) return;

        Transaction tx = dlg.getTransaction(UUID.randomUUID().toString());

        try{
            txDAO.save(tx);
            refreshTable();
        }catch(IOException ex){
            showError(ex);
        }
    }


    private void onEdit(){

        int r = table.getSelectedRow();

        if(r==-1){
            JOptionPane.showMessageDialog(this,"Select a row first");
            return;
        }

        String id = (String)tableModel.getValueAt(r,0);

        try{

            Transaction existing = txDAO.findAll().stream()
                    .filter(t->t.getId().equals(id))
                    .findFirst().orElse(null);

            if(existing==null) return;

            TransactionDialog dlg = new TransactionDialog(this,currentUser);

            dlg.setFields(existing.getDate().toString(),
                    existing.getType(),
                    existing.getCategory(),
                    existing.getAmount().toPlainString(),
                    existing.getDescription());

            dlg.setVisible(true);

            if(!dlg.isSaved()) return;

            Transaction updated = dlg.getTransaction(id);
            updated.setUsername(currentUser);

            txDAO.update(updated);

            refreshTable();

        }catch(Exception ex){
            showError(ex);
        }
    }


    private void onDelete(){

        int r = table.getSelectedRow();

        if(r==-1){
            JOptionPane.showMessageDialog(this,"Select a row first");
            return;
        }

        String id = (String)tableModel.getValueAt(r,0);

        int ok = JOptionPane.showConfirmDialog(
                this,
                "Delete selected transaction?",
                "Confirm",
                JOptionPane.YES_NO_OPTION
        );

        if(ok!=JOptionPane.YES_OPTION) return;

        try{
            txDAO.delete(id);
            refreshTable();
        }catch(Exception ex){
            showError(ex);
        }
    }


    private void onExport(){

        try{

            Path out = Path.of("data/export.csv");

            CSVExporter.exportToCsv(txDAO.findAll(),out);

            JOptionPane.showMessageDialog(this,"Exported to "+out.toAbsolutePath());

        }catch(Exception ex){
            showError(ex);
        }
    }


    private void refreshTable(){

        try{

            List<Transaction> all = txDAO.findAll();

            List<Transaction> userTx = all.stream()
                    .filter(t->t.getUsername().equals(currentUser))
                    .toList();

            double totalIncome = 0;
            double totalExpense = 0;

            tableModel.setRowCount(0);

            for(Transaction t : userTx){

                tableModel.addRow(new Object[]{
                        t.getId(),
                        t.getDate(),
                        t.getType(),
                        t.getCategory(),
                        t.getAmount(),
                        t.getDescription()
                });

                if(t.getType()==Transaction.Type.INCOME)
                    totalIncome += t.getAmount().doubleValue();
                else
                    totalExpense += t.getAmount().doubleValue();
            }

            double balance = totalIncome - totalExpense;

            totalIncomeLbl.setText("Total Income : "+totalIncome);
            totalExpenseLbl.setText("Total Expense : "+totalExpense);
            balanceLbl.setText("Balance : "+balance);

        }catch(Exception ex){
            showError(ex);
        }
    }


    private void onLogout(){

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Do you want to logout?",
                "Logout",
                JOptionPane.YES_NO_OPTION
        );

        if(confirm==JOptionPane.YES_OPTION){

            this.dispose();

            new LoginUI(userDAO,txDAO).setVisible(true);
        }
    }


    private void showError(Exception ex){

        ex.printStackTrace();

        JOptionPane.showMessageDialog(
                this,
                "Error : "+ex.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}