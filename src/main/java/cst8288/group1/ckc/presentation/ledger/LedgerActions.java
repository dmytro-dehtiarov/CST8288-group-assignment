package cst8288.group1.ckc.presentation.ledger;

import cst8288.group1.ckc.business.ValidationException;
import cst8288.group1.ckc.dataaccess.DaoException;
import cst8288.group1.ckc.presentation.AppServices;
import cst8288.group1.ckc.presentation.FormParams;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;

/**
 * Ledger pages. Each method matches the Action signature and is registered in Routes.
 *
 * @author Dmytro Dehtiarov
 */
public final class LedgerActions {

    // TEMPORARY: I use user 1 until the login filter puts the user in the session (#12)
    private static final int DEV_USER_ID = 1;

    private LedgerActions() { }

    /**
     * Shows the monthly statement: transactions, current balance and the amount to settle.
     *
     * <p>Handles {@code GET /ledger/statement?month=2026-12}. The {@code month} parameter is
     * optional and defaults to the current month. If it is not a valid year-month, the request
     * receives an error message and the statement uses the current month.</p>
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @return the ledger statement view
     * @throws DaoException if reading the ledger transactions or balances fails
     */
    public static String statement(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        YearMonth month = YearMonth.now();
        String inputMonth = request.getParameter("month");
        if (inputMonth != null && !inputMonth.isBlank()) {
            try {
                month = YearMonth.parse(inputMonth);
            } catch (DateTimeParseException e) {
                // Shows the error and fall back to the current month instead of failing the page
                request.setAttribute("error", "Month must look like 2026-12");
            }
        }

        BigDecimal toSettle = AppServices.LEDGER.getAmountToSettle(DEV_USER_ID, month);

        request.setAttribute("toSettle", toSettle);
        request.setAttribute("dueDate", month.plusMonths(1).atDay(10));
        request.setAttribute("title", "Statement");
        request.setAttribute("month", month);
        request.setAttribute("transactions", AppServices.LEDGER.getStatement(DEV_USER_ID, month));
        request.setAttribute("balance", AppServices.LEDGER.getBalance(DEV_USER_ID));
        return "ledger/statement";
    }

    /**
     * Records a simulated payment and returns to the statement.
     * POST /ledger/pay with amount and the month being viewed.
     *
     * @param request  the HTTP request
     * @param response the HTTP response
     * @return a redirect to the statement, or the statement with an error
     * @throws DaoException if saving or reading the ledger fails
     */
    public static String pay(HttpServletRequest request, HttpServletResponse response)
            throws DaoException {
        try {
            YearMonth month = parseMonth(request.getParameter("month"));
            BigDecimal amount = FormParams.requirePositiveDecimal(request.getParameter("amount"), "Amount");
            AppServices.LEDGER.pay(DEV_USER_ID, amount);
            return "redirect:/app/ledger/statement?paid=1&month=" + month;
        } catch (ValidationException e) {
            request.setAttribute("error", e.getMessage());
            return statement(request, response);
        }
    }

    private static YearMonth parseMonth(String raw) throws ValidationException {
        try {
            return YearMonth.parse(raw);
        } catch (DateTimeParseException | NullPointerException e) {
            throw new ValidationException("Month must look like 2026-12");
        }
    }
}