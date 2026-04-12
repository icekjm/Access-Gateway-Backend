package com.kjm.authgate.frm.repository;

import com.kjm.authgate.frm.entity.FnInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FnRepository extends JpaRepository<FnInfo, Long> {

    List<FnInfo> findByUseYn(String useYn);

    boolean existsByFnNoAndServiceYn(Long fnNo, String serviceYn);
    FnInfo findByFnNoAndServiceYn(Long fnNo, String serviceYn);
    FnInfo findByFnNo(Long fnNo);
}
