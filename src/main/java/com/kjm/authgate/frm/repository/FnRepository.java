package com.kjm.authgate.frm.repository;

import com.kjm.authgate.frm.entity.FnInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface FnRepository extends JpaRepository<FnInfo, Long> {

    List<FnInfo> findByUseYn(String useYn);

    boolean existsByFnNoAndFnNmAndServiceYn(Long fnNo, String fnNm, String serviceYn);
    FnInfo findByFnNoAndFnNmAndServiceYn(Long fnNo, String fnNm, String serviceYn);
    FnInfo findByFnNo(Long fnNo);
}
