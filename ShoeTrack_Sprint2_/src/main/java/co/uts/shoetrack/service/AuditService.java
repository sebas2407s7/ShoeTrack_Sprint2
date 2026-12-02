package co.uts.shoetrack.service;
import co.uts.shoetrack.domain.*;
import co.uts.shoetrack.repository.AuditLogRepository;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.HexFormat;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
@Service
public class AuditService {
    @Autowired AuditLogRepository logs;
    public String actor() {
        var auth=SecurityContextHolder.getContext().getAuthentication();
        return auth==null || !auth.isAuthenticated() ? "SISTEMA" : auth.getName();
    }
    @Transactional
    public synchronized void record(String action,String detail) {
        AuditLog log=new AuditLog();
        log.occurredAt=LocalDateTime.now(java.time.ZoneOffset.UTC).truncatedTo(java.time.temporal.ChronoUnit.MICROS); log.actor=actor(); log.action=action;
        log.detail=detail==null?"":detail.substring(0,Math.min(1000,detail.length()));
        log.previousHash=logs.findTopByOrderByIdDesc().map(l->l.hash).orElse("GENESIS");
        log.hash=hash(log.previousHash+"|"+log.occurredAt+"|"+log.actor+"|"+log.action+"|"+log.detail);
        logs.saveAndFlush(log);
    }
    private String hash(String s) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(s.getBytes(StandardCharsets.UTF_8))); }
        catch(Exception ex) { throw new IllegalStateException(ex); }
    }
    @Transactional(readOnly=true)
    public boolean validChain() {
        String previous="GENESIS";
        for(AuditLog l: logs.findAll(org.springframework.data.domain.Sort.by("id"))) {
            if(!previous.equals(l.previousHash) || !hash(previous+"|"+l.occurredAt+"|"+l.actor+"|"+l.action+"|"+l.detail).equals(l.hash)) return false;
            previous=l.hash;
        }
        return true;
    }
}
