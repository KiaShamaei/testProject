package ir.rahgozin.loan.retail.service.sectioninquiry;

import solutions.saman.base.RequestContext;
import solutions.saman.bluebank.services.GetSectionsResponse;

public interface SectionInquiryService {
    GetSectionsResponse sectionInquiry(RequestContext context);
}
