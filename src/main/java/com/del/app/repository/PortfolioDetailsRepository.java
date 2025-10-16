package com.del.app.repository;

import com.del.app.entity.PortLoanDetailsInfo;
import com.del.app.entity.PortfolioDetails;
import com.del.app.enums.PortUploadType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Date;
import java.util.List;
import java.util.Optional;

@Repository
public interface PortfolioDetailsRepository extends JpaRepository<PortfolioDetails, Long>, JpaSpecificationExecutor<PortfolioDetails> {

    List<PortfolioDetails> findAllByPortfolioName(String portfolioName);

    Optional<PortfolioDetails> findByPortfolioName(String portfolioName);


    PortfolioDetails findByPortfolioNameAndPortfolioNumber(String portfolioName, String portfolioNumber);

    @Query("SELECT MAX(p.version) FROM PortfolioDetails p WHERE p.portfolioName = :portfolioName AND p.portfolioNumber = :portfolioNumber")
    Integer findMaxVersionNameByPortfolioNameAndPortfolioNumber(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    @Query(value = "SELECT p.version FROM portfolio_details p WHERE p.portfolio_name = :portfolioName AND p.portfolio_number = :portfolioNumber ORDER BY p.last_modified_date DESC LIMIT 1", nativeQuery = true)
    String getMaxVersionByPortfolioNameAndPortfolioNumber(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    @Query("SELECT MAX(p.version) FROM PortfolioDetails p WHERE p.portfolioName = :portfolioName AND p.portfolioNumber = :portfolioNumber AND p.isActive = :isActive")
    BigDecimal findMaxActiveVersionByPortfolioNameAndPortfolioNumber(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber, @Param("isActive") Boolean isActive);

    @Query("SELECT MAX(p.version) FROM PortfolioDetails p WHERE p.portfolioName = :portfolioName AND p.portfolioNumber = :portfolioNumber AND p.isActive = true")
    BigDecimal findMaxVersionByPortfolioNameAndPortfolioNumber(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    PortfolioDetails findByPortfolioNameAndPortfolioNumberAndVersion(String portfolioName, String portfolioNumber, BigDecimal version);

    PortfolioDetails findByPortfolioNameAndPortfolioNumberAndVersionAndIsActive(String portfolioName, String portfolioNumber, BigDecimal version, Boolean isActive);

    @Query("SELECT pd FROM PortfolioDetails pd WHERE pd.portfolioName = :portfolioName AND pd.portfolioNumber = :portfolioNumber AND pd.isActive = true AND " +
            "pd.version = (SELECT MAX(p.version) FROM PortfolioDetails p WHERE p.portfolioName = :portfolioName AND p.portfolioNumber = :portfolioNumber AND p.isActive = true)")
    PortfolioDetails findByPortfolioNameAndPortfolioNumberAndMaxVersion(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);


    @Query("SELECT DISTINCT (p.portfolioName) FROM PortfolioDetails p")
    List<String> findAllPortfolioName();

    @Query("SELECT DISTINCT createdBy FROM PortfolioDetails")
    List<String> findDistinctCreatedBy();

    @Modifying
    @Transactional
    @Query("UPDATE PortfolioDetails pd SET pd.noOfSuccessAccounts = :noOfSuccessAccounts WHERE pd.id = :portfolioDetailsId")
    void updateNoOfSuccessAccounts(@Param("portfolioDetailsId") Long portfolioDetailsId, @Param("noOfSuccessAccounts") Long noOfSuccessAccounts);

    @Modifying
    @Transactional
    @Query("UPDATE PortfolioDetails pd SET pd.isActive = :isActive WHERE pd.id = :portfolioDetailsId")
    void updateIsActiveStatus(@Param("portfolioDetailsId") Long portfolioDetailsId, @Param("isActive") Boolean isActive);

    @Modifying
    @Transactional
    @Query("UPDATE PortfolioDetails pd SET pd.isActive = :isActive WHERE pd.portfolioName = :portfolioName AND pd.portfolioNumber = :portfolioNumber")
    void updateIsActiveStatusByPortfolioNameAndPortfolioNumber(@Param("isActive") Boolean isActive, @Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    @Query("SELECT pd FROM PortfolioDetails pd WHERE (pd.portfolioName, pd.portfolioNumber, pd.version) IN (SELECT p.portfolioName, p.portfolioNumber, MAX(p.version) " +
            "FROM PortfolioDetails p WHERE p.isActive= true GROUP BY p.portfolioName, p.portfolioNumber) AND isActive = true ORDER BY pd.lastModifiedDate DESC")
    Page<PortfolioDetails> findPortfolioDetailsOfLatestVersion(Pageable pageable);

    @Query("SELECT pd FROM PortfolioDetails pd WHERE (pd.portfolioName, pd.portfolioNumber, pd.version) IN (SELECT p.portfolioName, p.portfolioNumber, MAX(p.version) " +
            "FROM PortfolioDetails p WHERE p.portfolioName IN :portfolioNames AND p.portfolioNumber IN :portfolioNumbers AND p.isActive= true GROUP BY p.portfolioName, p.portfolioNumber) ORDER BY pd.lastModifiedDate DESC")
    Page<PortfolioDetails> findPortfolioDetailsByPortfolioNameAndNumber(@Param("portfolioNames") List<String> portfolioNames,
                                                                        @Param("portfolioNumbers") List<String> portfolioNumbers, Pageable pageable);
    @Query("SELECT pd FROM PortfolioDetails pd WHERE (pd.portfolioName, pd.portfolioNumber, pd.version) IN (SELECT p.portfolioName, p.portfolioNumber, MAX(p.version) " +
            "FROM PortfolioDetails p WHERE p.portfolioName IN :portfolioNames AND p.isActive= true GROUP BY p.portfolioName, p.portfolioNumber) ORDER BY pd.lastModifiedDate DESC")
    Page<PortfolioDetails> findPortfolioDetailsByPortfolioName(@Param("portfolioNames") List<String> portfolioNames, Pageable pageable);

    @Query("SELECT DISTINCT p.version FROM PortfolioDetails p WHERE p.isActive = true AND p.portfolioName IN :portfolioNames AND p.portfolioNumber IN :portfolioNumbers")
    List<BigDecimal> findAllDistinctVersionByPortfolioNamesAndNumbers(@Param("portfolioNames") List<String> portfolioNames, @Param("portfolioNumbers") List<String> portfolioNumbers);

    Page<PortfolioDetails> findAllByUploadTypeInAndIsActiveOrderByLastModifiedDateDesc(List<PortUploadType> uploadTypeList,Boolean isActive, Pageable pageable);

    Page<PortfolioDetails> findAllByPortfolioNameInAndPortfolioNumberInAndVersionInAndIsActiveAndUploadTypeInOrderByLastModifiedDateDesc(List<String> portfolioNames, List<String> portfolioNumbers, List<BigDecimal> version, Boolean isActive, List<PortUploadType> uploadTypeList, Pageable pageable);

    Page<PortfolioDetails> findAllByPortfolioNameInAndPortfolioNumberInAndUploadTypeInAndIsActiveOrderByLastModifiedDateDesc(List<String> portfolioNames, List<String> portfolioNumbers, List<PortUploadType> uploadTypeList, Boolean isActive, Pageable pageable);

    Page<PortfolioDetails> findAllByPortfolioNameInAndUploadTypeInAndIsActiveOrderByLastModifiedDateDesc(List<String> portfolioNames, List<PortUploadType> uploadTypeList ,Boolean isActive, Pageable pageable);

    @Query("Select SUM(p.noOfSuccessAccounts) FROM PortfolioDetails p where p.portfolioName =:portfolioName and portfolioNumber =:portfolioNumber and isActive = true and uploadType ='New'")
    Long getSumOfSuccessAccounts(@Param("portfolioName") String portfolioName, @Param("portfolioNumber") String portfolioNumber);

    boolean existsByPortfolioName(String portfolioName);
    boolean existsByPortfolioNameAndPortfolioNumber(String portfolioName, String portfolioNumber);

    @Query("SELECT COUNT(pd) FROM PortfolioDetails pd WHERE pd.isActive = :isActive AND pd.uploadType = :uploadType " +
            "AND (CAST(:fromDate as date) IS NULL OR Date(pd.creationDate) >= :fromDate) " +
            "AND (CAST(:toDate as date) IS NULL OR Date(pd.creationDate) <= :toDate)")
    long countByIsActiveAndUploadTypeAndCreationDate(@Param("isActive") Boolean isActive, @Param("uploadType") PortUploadType uploadType,
                                                     @Param("fromDate") Date fromDate, @Param("toDate") Date toDate);
    Boolean existsByIsActiveAndPortfolioNameAndPortfolioNumber(Boolean isActive, String portfolioName, String portfolioNumber);


    @Query("SELECT pd FROM PortfolioDetails pd WHERE (pd.portfolioName, pd.portfolioNumber, pd.version) IN (SELECT p.portfolioName, p.portfolioNumber, MAX(p.version) " +
            "FROM PortfolioDetails p WHERE p.isActive= true GROUP BY p.portfolioName, p.portfolioNumber) AND masterPortfolioId = :masterPortfolioId AND isActive= true")
    PortfolioDetails findPortfolioDetailsOfLatestVersionByMasterPortfolioId(@Param("masterPortfolioId") Long masterPortfolioId);
    List<PortfolioDetails> findByMasterPortfolioId(Long masterPortfolioId);
}
