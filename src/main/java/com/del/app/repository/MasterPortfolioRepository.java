package com.del.app.repository;

import com.del.app.entity.MasterPortfolio;
import com.del.app.service.servicemapper.IOriginalLenderMapper;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface MasterPortfolioRepository extends JpaRepository<MasterPortfolio,Long>, JpaSpecificationExecutor<MasterPortfolio> {
    Boolean existsByPortfolioNameAndPortfolioNumber(String portfolioName, String portfolioNumber);

    Optional<MasterPortfolio> findByPortfolioNameAndPortfolioNumber(String portfolioName, String portfolioNumber);

    @Query("SELECT MAX(CAST(p.portfolioNumber AS int)) FROM MasterPortfolio p WHERE p.portfolioName = :portfolioName")
    Integer findMaxPortfolioNumberByPortfolioName(@Param("portfolioName") String portfolioName);

    @Query("SELECT COUNT(e) FROM MasterPortfolio e WHERE e.portfolioName = :portfolioName AND e.intermediaryCode = :intermediaryCode")
    Integer findMaxPortIntermediaryNoByPortfolioNameAndIntermediaryCode(@Param("portfolioName") String portfolioName, @Param("intermediaryCode") String intermediaryCode);

    Boolean existsByPortfolioNameAndLenderCodeAndIntermediaryCodeAndPortfolioNumber(String portfolioName, String lenderCode,
                                                                                    String intermediaryCode, String portfolioNumber);

    @Query("SELECT DISTINCT createdBy FROM MasterPortfolio")
    List<String> findDistinctCreatedBy();

    Boolean existsByPortfolioName(String portfolioName);

    boolean existsByPortfolioNumberAndPortfolioName(String portfolioNumber, String portfolioName);

    @Query("SELECT DISTINCT (p.portfolioName) FROM MasterPortfolio p")
    List<String> findAllPortfolioName();
    @Query("SELECT DISTINCT (p.portfolioNumber) FROM MasterPortfolio p WHERE p.portfolioName = :portfolioName")
    List<String> findAllPortfolioNumberByPortfolioName(@Param("portfolioName") String portfolioName);
    @Query("SELECT DISTINCT (p.portfolioName) FROM MasterPortfolio p WHERE p.isActive =:status")
    List<String> findAllPortfolioName(@Param("status") Boolean status);
    @Query("SELECT DISTINCT (p.portfolioNumber) FROM MasterPortfolio p WHERE p.portfolioName = :portfolioName AND  p.isActive =:status")
    List<String> findAllPortfolioNumberByPortfolioName(@Param("portfolioName") String portfolioName, @Param("status") Boolean status);
    List<MasterPortfolio> findAllByPortfolioName(String portfolioName);

    @Query("SELECT MAX(lenderCode) FROM MasterPortfolio")
    Integer findMaxLenderCode();

    boolean existsByPortfolioNameAndLenderCode(String portfolioName, String lenderCode);

    @Modifying
    @Transactional
    @Query("UPDATE PortfolioDetails pd SET pd.isActive = :isActive WHERE pd.portfolioName = :portfolioName AND pd.portfolioNumber = :portfolioNumber")
    MasterPortfolio updateExistingMasterPortFolioByLenderCode(@Param("isActive")Boolean isActive,@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);
    @Query("SELECT DISTINCT(m.lenderCode) FROM MasterPortfolio m WHERE m.portfolioName = :portfolioName")
    String findLenderCodeByPortfolioName(@Param("portfolioName") String portfolioName);

    @Query("SELECT DISTINCT mp.portfolioName as portfolioName, mp.lenderCode as lenderCode from MasterPortfolio mp")
    List<IOriginalLenderMapper> findPortfolioNameAndLenderCode();

    @Query("SELECT mp.id from MasterPortfolio mp WHERE mp.portfolioName = :portfolioName AND mp.portfolioNumber = :portfolioNumber")
    Long findIdByPortfolioNameAndPortfolioNumber(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    Boolean findIsActiveById(Long masterPortfolioId);
    @Query("SELECT DISTINCT(m.portfolioName) FROM MasterPortfolio m WHERE m.lenderCode = :lenderCode")
    String findPortfolioNameByLenderCode(@Param("lenderCode") String lenderCode);
    @Query(value = "SELECT * FROM master_portfolio mp WHERE EXTRACT(year FROM mp.creation_date) IN :years",nativeQuery = true)
    List<MasterPortfolio> findAllByYears(@Param("years") List<Integer> years);

    @Query("SELECT DISTINCT mp.portfolioName FROM MasterPortfolio mp")
    List<String> findDistinctByPortfolioName();

    @Query(value = "SELECT * FROM master_portfolio mp WHERE EXTRACT(year FROM mp.creation_date) =:year AND mp.portfolio_name = :portfolioName AND mp.portfolio_number =:portfolioNumber AND EXTRACT(month FROM mp.creation_date) <=:month",nativeQuery = true)
    List<MasterPortfolio> findAllByMonths(@Param("portfolioName") String portfolioName,@Param("portfolioNumber") String portfolioNumber,@Param("year") Integer year, @Param("month") Integer month);
}

