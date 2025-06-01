package ir.rahgozin.loan.retail.base;

import ir.rahgozin.common.tokenmanager.AppUser;
import ir.rahgozin.common.tokenmanager.Principal;
import ir.rahgozin.common.tokenmanager.TokenType;
import ir.rahgozin.loan.cache.config.MasterCacheConfiguration;
import ir.rahgozin.loan.retail.model.enumuration.*;
import ir.rahgozin.loan.retail.repository.bffconfiguration.banner.BannerRepository;
import ir.rahgozin.loan.retail.repository.bffconfiguration.banner.entity.Banner;
import ir.rahgozin.loan.retail.repository.condition.ConditionSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateRepository;
import ir.rahgozin.loan.retail.repository.condition.ConditionTemplateSectionRepository;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionSection;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplate;
import ir.rahgozin.loan.retail.repository.condition.entity.ConditionTemplateSection;
import ir.rahgozin.loan.retail.repository.hint.HintProfileRepository;
import ir.rahgozin.loan.retail.repository.hint.entity.Hint;
import ir.rahgozin.loan.retail.repository.hint.entity.HintProfile;
import ir.rahgozin.loan.retail.repository.product.ProductRepository;
import ir.rahgozin.loan.retail.repository.product.entity.Product;
import ir.rahgozin.loan.retail.repository.section.SectionItemRepository;
import ir.rahgozin.loan.retail.repository.section.SectionRepository;
import ir.rahgozin.loan.retail.repository.section.entity.Section;
import ir.rahgozin.loan.retail.repository.section.entity.SectionItem;
import ir.rahgozin.loan.retail.utils.mockhandler.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.experimental.FieldDefaults;
import lombok.extern.log4j.Log4j2;
import org.apache.commons.lang3.RandomStringUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.jdbc.core.BatchPreparedStatementSetter;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.client.authentication.OAuth2AuthenticationToken;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.test.jdbc.JdbcTestUtils;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static ir.rahgozin.common.tokenmanager.SecurityUtils.JWT_USER;
import static ir.rahgozin.common.tokenmanager.SecurityUtils.SYSTEM_APP_USER;


@Service
@Log4j2
@FieldDefaults(level = AccessLevel.PRIVATE)
public class TestHelper {
    @Getter
    static final String TOKEN = "eyJ4NXQiOiJNV0l3TWpWa1pHWmhNR1l6WlRZMVl6YzJNR016WW1ZeVpUQTVNakkzWVRobFkyVmxaamhsWWciLCJraWQiOiJNV0l3TWpWa1pHWmhNR1l6WlRZMVl6YzJNR016WW1ZeVpUQTVNakkzWVRobFkyVmxaamhsWWciLCJhbGciOiJSUzI1NiJ9.eyJtaWJQcml2aWxlZ2VzIjoiRk9SQ0VEX09UUCIsInN1YiI6ImguaXphZHBhbmFoQGNhcmJvbi5zdXBlciIsImt5Y1N0YXR1cyI6IntcIld5aWdQQ1dSMmdEMW94ZUp5Mm81c1lcIjpcImNcIn0iLCJpc3MiOiJodHRwczpcL1wvbG9jYWxob3N0OjE0MjU3XC9vYXV0aDJcL3Rva2VuIiwibW9iaWxlIjoiMDkxMjgzMjE2NzIiLCJhdWQiOiJyaUMzTFJaX0tqRE5vaE56OXVscV93QzBfeklhIiwiVXNlck9UUFN0YXR1cyI6IkZJTkFMIiwiUGFydHlJZCI6IjUwMDAxMzI3IiwiYXpwIjoicmlDM0xSWl9LakROb2hOejl1bHFfd0MwX3pJYSIsInNjb3BlIjoib3BlbmlkIiwiRm9yY2VDaGFuZ2UiOiJGYWxzZSIsImV4cCI6MTcyNTk1NTY2OCwiaWF0IjoxNzI1OTUyMDY4LCJqdGkiOiIwZDRhZWI1OS05MmUzLTRjMDAtOTBhMy1mZGMyMDhjZDJlNzEifQ.a15OhgyOZOkjlvx4oRPPN13u1Empk6yh0iQvYOmy6n2pyu8Um7KvXlCH6h7kaLl0O5hE9Q3yC_Enz4ZKuAaRcNlp_kn5EFnmtkZAQIkHE5OE5qN2zFdNPRZCuTyeOonoKgudrPXmfWbcZwWZw7FJmVKJAMjAc10qf6n8pqLuZNOpBnTBXRlaR7rvrjFO6yB1Xe1thY9hPVgCLZSwiEtfUGXlclTitYU1uY84abcnt6cP7DZcbm5MB6SoWEFaC-awCfyIU4Hk5I9WnAFoQl8nkeloXDfANeQfeZINwRBOhxk-a8HUyFHyRpQ9xs-N_wgfL-jKFl3rrVQIjcR9SK08NA";
    @Getter
    static final String USER_CIF = "500001327";
    @Autowired
    CacheManager cacheManager;
    @Autowired
    JdbcTemplate jdbcTemplate;
    @Autowired
    HintProfileRepository hintProfileRepository;
    @Autowired
    SectionRepository sectionRepository;
    @Autowired
    ProductMockHandler productMockHandler;
    @Autowired
    ProductRepository productRepository;
    @Autowired
    SectionItemRepository sectionItemRepository;
    @Autowired
    ConditionTemplateRepository conditionTemplateRepository;
    @Autowired
    ConditionSectionRepository conditionSectionRepository;
    @Autowired
    ConditionTemplateSectionRepository conditionTemplateSectionRepository;
    @Autowired
    BannerRepository bannerRepository;

    public static void initCifClient() {
        initCifClient("SYSTEM");
    }

    public static void initCifClient(String cif) {
        Principal principal = new Principal(SYSTEM_APP_USER, "TEST_USER", cif, TokenType.CLIENT_CIF);
        OAuth2User oAuth2User = new DefaultOAuth2User(AuthorityUtils.createAuthorityList("ROLE_USER"),
                Collections.singletonMap(JWT_USER, principal), JWT_USER);
        OAuth2AuthenticationToken oAuth2AuthenticationToken = new OAuth2AuthenticationToken(oAuth2User, oAuth2User.getAuthorities(), "client-id");
        oAuth2AuthenticationToken.setDetails(TOKEN);
        SecurityContextHolder.getContext().setAuthentication(oAuth2AuthenticationToken);
    }

    public static void initTPClient() {
        AppUser appUser = new AppUser();
        appUser.setUserName("test_app_user");
        appUser.setName("app_user");
        appUser.setId(1L);
        Principal principal = new Principal(appUser, appUser.getName(), appUser.getUserName(), TokenType.SYSTEM);
        OAuth2User oAuth2User = new DefaultOAuth2User(AuthorityUtils.createAuthorityList("ROLE_USER"),
                Collections.singletonMap(JWT_USER, principal), JWT_USER);
        OAuth2AuthenticationToken oAuth2AuthenticationToken = new OAuth2AuthenticationToken(oAuth2User, oAuth2User.getAuthorities(), "client-id");
        oAuth2AuthenticationToken.setDetails("token");
        SecurityContextHolder.getContext().setAuthentication(oAuth2AuthenticationToken);
    }

    public void clearALLCaches() {
        log.info("clearALLCaches...");
        for (String cacheName : cacheManager.getCacheNames()) {
            Optional.ofNullable(MasterCacheConfiguration.getValueTypeMappings().get(cacheName))
                    .map(unused -> cacheManager.getCache(cacheName))
                    .ifPresent(Cache::clear);
        }
    }


    public void clearDataBase() {
        JdbcTestUtils.deleteFromTables(jdbcTemplate,
                "LR_CONDITION_TEMPLATE_PRODUCT",
                "LR_CONDITION_TEMPLATE_PRODUCT",
                "LR_CONDITION_TEMPLATE_SECTION",
                "LR_CONDITION_SECTION",
                "LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY",
                "LR_CONDITION_TEMPLATE",
                "LR_CONFIGURATION",
                "LR_HINT_PROFILE_HINTS",
                "LR_PRODUCT_PLAN",
                "LR_PRODUCT_PROPERTY",
                "LR_PROPERTY",
                "LR_PRODUCT",
                "LR_HINT",
                "LR_BANNER",
                "LR_SECTION_ITEM",
                "LR_SECTION",
                "LR_HINT_PROFILE"
        );
    }

    public void clearAppConfiguration(String key, String groupType, String value) {
        if (Objects.isNull(value)) {
            JdbcTestUtils.deleteFromTableWhere(jdbcTemplate, "LR_CONFIGURATION", "key=? and GROUP_TYPE=?", key, groupType);
        } else {
            JdbcTestUtils.deleteFromTableWhere(jdbcTemplate, "LR_CONFIGURATION", "key=? and GROUP_TYPE=? and value=?", key, groupType, value);
        }
    }

    public Product saveSectionsAndProducts(boolean inquiryRequired, boolean hasPreInitiate) {
        AtomicReference<SectionItem> primarySectionItem = new AtomicReference<>();
        List<HintProfile> hintProfiles = hintProfileRepository.findAll().stream().filter(profile -> profile.getName().equals("GENERAL")).toList();
        AtomicInteger productCode = new AtomicInteger(20);
        SectionMockHandler.mockActiveSectionList().forEach(section -> {
            Section savedSection = sectionRepository.saveAndFlush(section);
            SectionItem sectionItem = new SectionItem();
            sectionItem.setPriority(1);
            sectionItem.setVisible(true);
            sectionItem.setSection(savedSection);
            sectionItem = sectionItemRepository.saveAndFlush(sectionItem);
            if (section.getType().equals(SectionType.PRIMARY)) {
                primarySectionItem.set(sectionItem);
            }

            if (section.getType().equals(SectionType.GUARANTEE)) {
                Banner updateBanner = BannerMockHandler.mockUpdateBanners();
                updateBanner.setSectionItem(sectionItem);
                bannerRepository.save(updateBanner);
            } else {
                Product product = productMockHandler.mockProduct(savedSection.getType());
                product.setProperties(null);
                product.setCode(String.valueOf(productCode.get()));
                product.setCreditEngineInquiryRequired(inquiryRequired);
                product.setHasPreInitiate(hasPreInitiate);
                product.setHintProfileId(hintProfiles.get(0).getId());
                product.setSectionItem(sectionItem);
                product.setVisibleBanner(true);
                product.setVisibleInLoanList(true);
                product.setCancelable(true);
                productRepository.saveAndFlush(product);
                productCode.addAndGet(10);
            }
        });
        Product defaultProdut = productMockHandler.mockProduct(SectionType.PRIMARY);
        defaultProdut.setProperties(null);
        defaultProdut.setCode("10");
        defaultProdut.setCreditEngineInquiryRequired(inquiryRequired);
        defaultProdut.setHasPreInitiate(hasPreInitiate);
        defaultProdut.setHintProfileId(hintProfiles.get(0).getId());
        defaultProdut.setSectionItem(primarySectionItem.get());
        defaultProdut.setVisibleBanner(true);
        defaultProdut.setVisibleInLoanList(true);
        defaultProdut.setCancelable(true);
        defaultProdut = productRepository.saveAndFlush(defaultProdut);
        return defaultProdut;
    }

    public void saveAllHintsAndTheirProfile() {
        List<Hint> hints = HintMockHandler.mockHintList();
        hints.forEach(hint -> hint.setId(null));
        //todo add hint repository and use it for inserting hints
        jdbcTemplate.batchUpdate("INSERT INTO LR_HINT (ID, MESSAGE, PLACEHOLDERS, TYPE, POSITION, ALERT_LEVEL, STATE, KEY, HAS_ICON," +
                                 "                         MESSAGE_ALIGNMENT," +
                                 "                         POSITION_NUMBER, PAGE, STATUS)" +
                                 " VALUES (HINT_SEQUENCE.nextval,?,?,?,?,?,?,?,?,?,?,?,?)", new BatchPreparedStatementSetter() {

            public void setValues(PreparedStatement ps, int i) throws SQLException {
                ps.setString(1, hints.get(i).getMessage());
                ps.setString(2, hints.get(i).getPlaceHolders());
                ps.setString(3, hints.get(i).getType().toString());
                ps.setString(4, hints.get(i).getPosition().toString());
                ps.setString(5, hints.get(i).getAlertLevel().toString());
                ps.setString(6, String.valueOf(hints.get(i).getState()));
                ps.setString(7, hints.get(i).getKey().toString());
                ps.setBoolean(8, hints.get(i).isHasIcon());
                ps.setString(9, hints.get(i).getMessageAlignment().toString());
                ps.setInt(10, hints.get(i).getPositionNumber());
                ps.setString(11, hints.get(i).getPage().toString());
                ps.setString(12, hints.get(i).getStatus().toString());
            }

            public int getBatchSize() {
                return hints.size();
            }
        });
        List<Hint> hintList = jdbcTemplate.query("SELECT * FROM LR_HINT", new RowMapper<Hint>() {
            @Override
            public Hint mapRow(ResultSet rs, int rowNum) throws SQLException {
                Hint hint = new Hint();
                hint.setId(rs.getLong("ID"));
                hint.setMessage(rs.getString("MESSAGE"));
                hint.setPlaceHolders(rs.getString("PLACEHOLDERS"));
                hint.setType(HintTypeEnum.valueOf(rs.getString("TYPE")));
                hint.setPosition(HintPositionEnum.valueOf(rs.getString("POSITION")));
                hint.setAlertLevel(AlertLevelEnum.valueOf(rs.getString("ALERT_LEVEL")));
                hint.setState(Hint.State.valueOf(rs.getString("STATE")));
                hint.setKey(HintKey.valueOf(rs.getString("KEY")));
                hint.setHasIcon(rs.getBoolean("HAS_ICON"));
                hint.setMessageAlignment(Hint.MessageAlignment.valueOf(rs.getString("MESSAGE_ALIGNMENT")));
                hint.setPositionNumber(rs.getInt("POSITION_NUMBER"));
                hint.setPage(Hint.Page.valueOf(rs.getString("PAGE")));
                hint.setStatus(Hint.HintStatus.valueOf(rs.getString("STATUS")));
                return hint;
            }
        });
        HintProfile hintProfile = new HintProfile();
        hintProfile.setName("GENERAL");
        HintProfile savedProfile = hintProfileRepository.saveAndFlush(hintProfile);
        List<Long> hintIds = hintList.stream().map(Hint::getId).toList();
        jdbcTemplate.batchUpdate("INSERT INTO LR_HINT_PROFILE_HINTS (HINT_PROFILE_ID, HINT_ID)" +
                                 " VALUES (?,?)", new BatchPreparedStatementSetter() {

            public void setValues(PreparedStatement ps, int i) throws SQLException {
                ps.setLong(1, savedProfile.getId());
                ps.setLong(2, hintIds.get(i));
            }

            public int getBatchSize() {
                return hintIds.size();
            }
        });
    }

    public void saveGrayListFirstStepTemplateForProduct(Product product) {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.GRAY_LIST_FIRST_STEP);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> sectionsForGrayListFirstStep = ConditionSectionMockHandler.getSectionsForGrayListFirstStep();
        saveConditionSectionsAndItsRelationWithTemplate(sectionsForGrayListFirstStep, savedConditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_PRODUCT (ID, PRODUCT_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", product.getId(), savedConditionTemplate.getId());
        product.setConditionTemplates(Set.of(conditionTemplate));
        conditionTemplateSectionRepository.saveAll(sectionsForGrayListFirstStep);
    }

    public void saveWaitingForInquiryTemplateForProduct(Product product) {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.WAITING_FOR_INQUIRY);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> sectionsForWaitingForInquiry = ConditionSectionMockHandler.getSectionsForWaitingForInquiry();
        saveConditionSectionsAndItsRelationWithTemplate(sectionsForWaitingForInquiry, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_PRODUCT (ID, PRODUCT_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", product.getId(), savedConditionTemplate.getId());
        product.setConditionTemplates(Set.of(conditionTemplate));
        conditionTemplateSectionRepository.saveAll(sectionsForWaitingForInquiry);
    }

    public void saveFailureStateTemplateForProduct(Product product) {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.EXTERNAL_INQUIRY_FAILED);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> sectionsForWaitingForInquiry = ConditionSectionMockHandler.mockExternalInquiryFailedTemplateSection();
        saveConditionSectionsAndItsRelationWithTemplate(sectionsForWaitingForInquiry, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_PRODUCT (ID, PRODUCT_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", product.getId(), savedConditionTemplate.getId());
        product.setConditionTemplates(Set.of(conditionTemplate));
        conditionTemplateSectionRepository.saveAll(sectionsForWaitingForInquiry);
    }

    public void saveWaitingForAddGuarantorStateTemplateForProduct(Product product) {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.WAITING_FOR_ADD_GUARANTOR);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> sectionsForWaitingForAddGuarantor = ConditionSectionMockHandler.mockWaitingForAddGuarantorSections();
        saveConditionSectionsAndItsRelationWithTemplate(sectionsForWaitingForAddGuarantor, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_PRODUCT (ID, PRODUCT_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", product.getId(), savedConditionTemplate.getId());
        product.setConditionTemplates(Set.of(conditionTemplate));
        conditionTemplateSectionRepository.saveAll(sectionsForWaitingForAddGuarantor);
    }

    public void saveConditionSectionsAndItsRelationWithTemplate(List<ConditionTemplateSection> sections, ConditionTemplate conditionTemplate) {
        sections.forEach(conditionTemplateSection -> {
            conditionTemplateSection.setId(null);
            ConditionSection conditionSection = conditionTemplateSection.getConditionSection();
            conditionSection.setId(null);
            if (conditionSection.getConditionSectionChild() != null) {
                ConditionSection conditionSectionChild = conditionSection.getConditionSectionChild();
                conditionSectionChild.setId(null);
                ConditionSection savedChild = conditionSectionRepository.saveAndFlush(conditionSectionChild);
                conditionSection.setConditionSectionChild(savedChild);
            }
            ConditionSection savedSection = conditionSectionRepository.saveAndFlush(conditionSection);
            conditionTemplateSection.setConditionSection(savedSection);
            conditionTemplateSection.setConditionTemplate(conditionTemplate);
        });
    }

    public void saveRequiredConfigs() {
        jdbcTemplate.update("insert into LR_CONFIGURATION (ID, CREATED_BY, CREATED_DATE, LAST_MODIFIED_BY, LAST_MODIFIED_DATE, KEY, VALUE, DESCRIPTION, VALUE_TYPE, GROUP_TYPE, GROUP_KEY) VALUES (LR_CONFIGURATION_SEQUENCE.nextval, 1, sysdate, 1, sysdate, 'LOAN_APPLICATION_INQUIRY_REJECTED_DISABLED_MESSAGE','action://toast/display?message=%s days to reinquiry&event.action=reinquiry-disabled','toast error message for re-inquiry unavailable state', 'GENERAL', 'GENERAL', null)");
        jdbcTemplate.update("insert into LR_CONFIGURATION (ID, CREATED_BY, CREATED_DATE, LAST_MODIFIED_BY, LAST_MODIFIED_DATE, KEY, VALUE, DESCRIPTION, VALUE_TYPE, GROUP_TYPE, GROUP_KEY) VALUES (LR_CONFIGURATION_SEQUENCE.nextval, 1, sysdate, 1, sysdate, 'APP_MIN_VERSION_REQUIRED_FOR_GETTING_ACCOUNT_NUMBER','3.6.0','مینیموم ورژن اپ که بعد از آن شماره حساب باید ست شود', 'GENERAL', 'GENERAL', null)");
    }

    public void saveWaitingForGuarantorApproveStateTemplateForProduct(Product product) {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.WAITING_FOR_GUARANTOR_APPROVE);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> sectionsForWaitingForGuarantorApprove = ConditionSectionMockHandler.mockWaitingGuarantorApproveSections();
        saveConditionSectionsAndItsRelationWithTemplate(sectionsForWaitingForGuarantorApprove, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_PRODUCT (ID, PRODUCT_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", product.getId(), savedConditionTemplate.getId());
        product.setConditionTemplates(Set.of(conditionTemplate));
        conditionTemplateSectionRepository.saveAll(sectionsForWaitingForGuarantorApprove);
    }

    public void saveConfiguration(BFFConfigurationEnum bffConfigurationEnum, String value) {
        jdbcTemplate.execute("""
                insert into LR_CONFIGURATION (ID, CREATED_BY, CREATED_DATE, LAST_MODIFIED_BY, LAST_MODIFIED_DATE, KEY, VALUE,
                                                  DESCRIPTION, VALUE_TYPE, GROUP_TYPE, GROUP_KEY)
                    VALUES (LR_CONFIGURATION_SEQUENCE.nextval, 1, sysdate, 1, sysdate, '%s',
                            '%s',
                            'test description', 'GENERAL', 'GENERAL', null)
                
                """.formatted(bffConfigurationEnum, value));
    }

    public void saveNotApprovedAndRolledBackToWaitingForAddGuarantorStateTemplateForProduct(Product product) {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.NOT_APPROVED_AND_ROLLED_BACK_TO_WAITING_FOR_ADD_GUARANTOR);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> sectionsForWaitingForGuarantorApprove = ConditionSectionMockHandler.mockNotApprovedWaitingForAddGuarantorSections();
        saveConditionSectionsAndItsRelationWithTemplate(sectionsForWaitingForGuarantorApprove, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_PRODUCT (ID, PRODUCT_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", product.getId(), savedConditionTemplate.getId());
        product.setConditionTemplates(Set.of(conditionTemplate));
        conditionTemplateSectionRepository.saveAll(sectionsForWaitingForGuarantorApprove);
    }

    public void saveGuaranteeWaitingForApprove() {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.GUARANTEE_WAITING_FOR_APPROVE);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> guaranteeWaitingForApproveSections = ConditionSectionMockHandler.getSectionsForGuaranteeWaitingForApprove();
        saveConditionSectionsAndItsRelationWithTemplate(guaranteeWaitingForApproveSections, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY (ID, JOURNEY_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", null, savedConditionTemplate.getId());
        conditionTemplateSectionRepository.saveAll(guaranteeWaitingForApproveSections);
    }

    public void saveGuaranteeWaitingForOtherApprove() {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.GUARANTEE_WAITING_FOR_OTHER_APPROVE);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> guaranteeWaitingForOtherApproveSections = ConditionSectionMockHandler.getSectionsForGuaranteeWaitingForOtherApprove();
        saveConditionSectionsAndItsRelationWithTemplate(guaranteeWaitingForOtherApproveSections, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY (ID, JOURNEY_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", null, savedConditionTemplate.getId());
        conditionTemplateSectionRepository.saveAll(guaranteeWaitingForOtherApproveSections);
    }

    public void saveGuaranteeInquiryRejectedGuarantorAndCustomer() {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> guaranteeInquiryRejectedGuarantorAndCustomerSections = ConditionSectionMockHandler.getSectionsForGuaranteeInquiryRejectedGuarantorAndCustomer();
        saveConditionSectionsAndItsRelationWithTemplate(guaranteeInquiryRejectedGuarantorAndCustomerSections, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY (ID, JOURNEY_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", null, savedConditionTemplate.getId());
        conditionTemplateSectionRepository.saveAll(guaranteeInquiryRejectedGuarantorAndCustomerSections);
    }

    public void saveGuaranteeInquiryRejectedOtherGuarantorsAndCustomer() {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.GUARANTEE_INQUIRY_REJECTED_OTHER_GUARANTOR_AND_CUSTOMER);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> guaranteeInquiryRejectedOtherGuarantorsAndCustomerSections = ConditionSectionMockHandler.getSectionsForGuaranteeInquiryRejectedOtherGuarantorsAndCustomer();
        saveConditionSectionsAndItsRelationWithTemplate(guaranteeInquiryRejectedOtherGuarantorsAndCustomerSections, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY (ID, JOURNEY_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", null, savedConditionTemplate.getId());
        conditionTemplateSectionRepository.saveAll(guaranteeInquiryRejectedOtherGuarantorsAndCustomerSections);
    }

    public void saveGuaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholder() {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.GUARANTEE_INQUIRY_REJECTED_GUARANTOR_AND_CUSTOMER_WITH_PLACEHOLDER);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> guaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholderSections = ConditionSectionMockHandler.getSectionsForGuaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholder();
        saveConditionSectionsAndItsRelationWithTemplate(guaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholderSections, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY (ID, JOURNEY_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", null, savedConditionTemplate.getId());
        conditionTemplateSectionRepository.saveAll(guaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholderSections);
    }

    public void saveGuaranteeWaitingForEstablish() {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.GUARANTEE_WAITING_FOR_ESTABLISH);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> guaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholderSections = ConditionSectionMockHandler.getSectionsForGuaranteeWaitingForEstablish();
        saveConditionSectionsAndItsRelationWithTemplate(guaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholderSections, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY (ID, JOURNEY_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", null, savedConditionTemplate.getId());
        conditionTemplateSectionRepository.saveAll(guaranteeInquiryRejectedGuarantorAndCustomerWithPlaceholderSections);
    }

    public void saveGuaranteeWithRolledBackAfterContractChanged() {
        ConditionTemplate conditionTemplate = new ConditionTemplate();
        conditionTemplate.setCode(RandomStringUtils.randomAlphabetic(7));
        conditionTemplate.setType(ConditionTemplate.Type.MAIN);
        conditionTemplate.setTitle("test");
        conditionTemplate.setState(ConditionTemplate.State.GUARANTEE_ROLLED_BACK_BECAUSE_GUARANTOR_CHANGED_AFTER_INQUIRY);
        conditionTemplate.setDescription("test description");
        ConditionTemplate savedConditionTemplate = conditionTemplateRepository.saveAndFlush(conditionTemplate);

        List<ConditionTemplateSection> conditionTemplateSectionList = ConditionSectionMockHandler.getSectionsForGuaranteeAfterRolledBack();
        saveConditionSectionsAndItsRelationWithTemplate(conditionTemplateSectionList, conditionTemplate);
        jdbcTemplate.update("insert into LR_CONDITION_TEMPLATE_GUARANTEE_JOURNEY (ID, JOURNEY_ID, CONDITION_TEMPLATE_ID) VALUES (1,?,?)", null, savedConditionTemplate.getId());

        conditionTemplateSectionRepository.saveAll(conditionTemplateSectionList);
    }
}
