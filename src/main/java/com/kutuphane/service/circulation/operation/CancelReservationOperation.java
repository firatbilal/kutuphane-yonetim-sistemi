package com.kutuphane.service.circulation.operation;

import com.kutuphane.config.*;
import com.kutuphane.dao.circulation.*;
import com.kutuphane.event.*;
import com.kutuphane.exception.*;
import com.kutuphane.model.circulation.*;
import com.kutuphane.service.catalog.*;
import com.kutuphane.service.user.MemberService;
import java.time.LocalDate;
import java.util.List;

/** Toplu iptalde tüm serbest bırakmalar tek transaction içindedir. */
public class CancelReservationOperation extends CirculationOperation {
    private final Integer id;
    private final ReservationDao dao = new ReservationDao();
    private List<Reservation> rows;

    public CancelReservationOperation(int id) { this.id = id; }
    public CancelReservationOperation() { this.id = null; }

    @Override protected void validate() {
        if (id == null) {
            SessionManager.getInstance().requireStaff();
            rows = dao.expired(LocalDate.now().minusDays(SystemSettings.getInstance().getReservationHoldDays()));
        } else {
            var row = dao.lock(id);
            requireMemberOrStaff(row.getMemberId());
            if (row.getStatus() != ReservationStatus.WAITING && row.getStatus() != ReservationStatus.READY)
                throw new BusinessException("Yalnızca aktif rezervasyon iptal edilebilir.");
            rows = List.of(row);
        }
    }

    @Override protected void perform() {
        for (var row : rows) {
            if (row.getStatus() == ReservationStatus.READY)
                new CopyService().releaseReservation(row.getCopyId());
        }
    }

    @Override protected void save() {
        for (var row : rows) {
            dao.finish(row, ReservationStatus.CANCELLED);
            String title = bookTitle(row.getBookId());
            events.add(new LibraryEvent(LibraryEventType.RESERVATION_CANCELLED, row.getMemberId(),
                    row.getBookId(), row.getCopyId(), title + " rezervasyonunuz iptal edildi."));
            // Hazır (ayrılmış) kopya, ister süre dolsun ister üye/personel iptal etsin,
            // aynı transaction içinde sıradaki üyeye devredilir; rafta sahipsiz kalmaz.
            if (row.getStatus() == ReservationStatus.READY && row.getCopyId() != null) {
                var next = dao.first(row.getBookId());
                if (next == null) continue;
                new CopyService().reserve(row.getCopyId());
                dao.assign(next.getId(), row.getCopyId());
                events.add(LibraryEvent.ready(next, row.getCopyId(), title));
            }
        }
    }

    public int getCount() { return rows.size(); }
}
