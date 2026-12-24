package com.wemakeprice.escrow.api.service.cart;

import static com.wemakeprice.escrow.common.dto.response.EscrowApiResult.CART_OPTION_VALIDATION_50403;

import com.wemakeprice.escrow.api.core.exception.CartValidationException;
import com.wemakeprice.escrow.api.mapper.order.CartMapper;
import com.wemakeprice.escrow.api.service.cart.PrdServiceHelper.DBType;
import com.wemakeprice.escrow.api.service.order.discount.CartDiscountFinder;
import com.wemakeprice.escrow.common.Constants;
import com.wemakeprice.escrow.common.dto.benefit.discount.DiscountOrderGetDto;
import com.wemakeprice.escrow.common.dto.cart.Cart;
import com.wemakeprice.escrow.common.dto.cart.CartOption;
import com.wemakeprice.escrow.common.dto.cart.CartRequest;
import com.wemakeprice.escrow.common.dto.cart.SearchType;
import com.wemakeprice.escrow.common.dto.order.Conditions;
import com.wemakeprice.escrow.common.dto.order.coupon.OrderCoupon;
import com.wemakeprice.escrow.common.dto.prod.Addition;
import com.wemakeprice.escrow.common.dto.prod.Basic;
import com.wemakeprice.escrow.common.dto.prod.BrandNameType;
import com.wemakeprice.escrow.common.dto.prod.Etc;
import com.wemakeprice.escrow.common.dto.prod.MainImg;
import com.wemakeprice.escrow.common.dto.prod.MartProdBranch;
import com.wemakeprice.escrow.common.dto.prod.Option;
import com.wemakeprice.escrow.common.dto.prod.Partner;
import com.wemakeprice.escrow.common.dto.prod.Prod;
import com.wemakeprice.escrow.common.dto.prod.Sale;
import com.wemakeprice.escrow.common.dto.prod.Ship;
import com.wemakeprice.escrow.common.dto.prod.ShipMethod;
import com.wemakeprice.escrow.common.dto.prod.ThumbImg;
import com.wemakeprice.green.web.client.header.UserAgentType;
import com.wemakeprice.order.LogMarker;
import com.wemakeprice.order.product.Products;
import com.wemakeprice.order.product.PurchaseLimitDurationType;
import com.wemakeprice.order.product.SelectedOption;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.CollectionUtils;
import org.springframework.util.StringUtils;

/**
 * // TODO: 2017- 9- 18 상품번호를 DB 에서 먼저 조회하고, 해당 상품번호별로 Option 번호를 조회하는 방안
 * // TODO: 2017- 9- 18 위 방안으로 할경우 1번에 대한 Java 로직을 삭제 가능할 것으로 보임.
 * Created by we on 2017- 2- 14.
 *
 * 장바구니 상품을 하기 기준으로 정렬
 * 1. 최신수정일 기준으로 정렬 (DB 에서 order by 날짜로 정렬)
 * 2. 최신수정일이 빠른순으로 해서 상품코드가 동일한 옵션상품을 묶음
 * 3. 상품 API 를 호출하여 상품정보 추가
 * 4. 묶음배송 Json 형식을 만들기 위해 배송비정책이 동일한 상품군 끼리 묶음.
 */
@Slf4j
@RequiredArgsConstructor
@Service
public class CartSortService {

    private final CartMapper cartMapper;
    private final PrdService prdService;
    private final CartDiscountFinder cartDiscountFinder;

    /**
     * 장바구니 리스트 정렬
     * 1. 상품코드 기준 정렬
     * 2. 상품 API 에 있는 상품정보 저장
     */
    public CartProductSortCollection getCartProductSortCollection(CartRequest cartRequest, List<Cart> cartList, Boolean isAdult) {
        return selectProdInformation(cartRequest, groupingByProductOptions(cartList), isAdult != null && isAdult);
    }

    /**
     * 장바구니 리스트 상품 옵션별로 그룹핑
     * 1. 상품코드 기준
     * 2. 동일상품코드에 옵션별 묶음
     * 3. 옵션노출 순서로 정렬
     */
    public List<Cart> groupingByProductOptions(List<Cart> cartList) {

        /*
         * CartOption Group : Collection 방식
         * 하기 정렬 문제발생시 POJO 방식으로 대체 해야함.
         */

        Map<Long, List<Cart>> groupByProdNoMap = cartList.stream()
            .collect(Collectors.groupingBy(Cart::getProdNo, Collectors.toList()));

        // 대상상품 중복제거(Collectors.groupingBy에 사용시 정렬이 안되어 정렬하기 위해 사용함).
        List<Long> prodNoList = cartList.stream()
            .filter(distinctByKey(Cart::getProdNo))
            .map(Cart::getProdNo)
            .collect(Collectors.toList());

        List<Cart> rtnCartList = new ArrayList<>();
        for (Long prodNo : prodNoList) {
            List<Cart> groupCartList = groupByProdNoMap.get(prodNo);
            List<CartOption> cartOptionList = groupCartList.stream()
                .map(p ->
                    CartOption.create(p.getCartSeq(), p.getOptNo(), p.getDepth(), p.getTopt1Title(), p.getTopt1Val(), p.getTopt2Title(), p.getTopt2Val(), p.getQty())
                ).collect(Collectors.toList());

            // 상품정보 이동
            Cart cartProd = groupCartList.get(0);
            cartProd.setCartOption(cartOptionList);

            rtnCartList.add(cartProd);
        }

        return rtnCartList;
    }

    /**
     * 장바구니에 저장된 상품정보 조회
     * searchType : (CART : 장바구니리스트에서 호출, OPTION : 옵션수정에서 호출)
     */
    private CartProductSortCollection selectProdInformation(CartRequest cartRequest, List<Cart> cartList, boolean isAdult) {

        // fdeal-api 조회
        List<Prod> prodList = prdService.optionSelectV2(PrdServiceHelper.createProdOptions(cartList), DBType.SLAVE, cartRequest.getMid());

        // 대상상품정보를 Map 방식으로 변환
        Products products = Products.create(prodList);

        // 장바구니제한 상품정보
        Map<Long, String> cartLimitMap = prodList.stream()
            .collect(Collectors.toMap(p -> p.getBasic().getProdNo(), p -> p.getSale().getBasketLimitYn()));

        List<Cart> deleteProdCartList = new ArrayList<>();
        List<Cart> deleteOptCartList = new ArrayList<>();
        List<Conditions> conditionList = new ArrayList<>();

        for (Iterator<Cart> itCart = cartList.iterator(); itCart.hasNext(); ) {
            Cart cart = itCart.next();
            // 장바구니제한상품 삭제 / 구매하기시는 제외
            if ("Y".equals(cartLimitMap.get(cart.getProdNo())) && !"Y".equals(cartRequest.getSelectionYn())) {
                cartMapper.deleteCartLimitProd(cart.getCartNo(), cart.getProdNo());
                itCart.remove();
                continue; // [장바구니]상품목록 조회시 장바구니제한 상품일 경우 상품목록에서 제거후 다음상품 진행
            }

            // 대상상품정보 매핑
            Prod prod = products.get(cart.getProdNo());
            // 대상상품정보가 없을경우 해당 장바구니에서 삭제 처리한다.
            if (prod == null) {
                Cart deleteCart = new Cart();
                deleteCart.setCartNo(cart.getCartNo());
                deleteCart.setProdNo(cart.getProdNo());
                deleteCart.setCartSeq(cart.getCartSeq());
                deleteCart.setMid(cartRequest.getMid());

                deleteProdCartList.add(deleteCart);
                itCart.remove();

            } else {
                Basic basic = prod.getBasic();
                Ship ship = prod.getShip();
                Option option = prod.getOption();

                if (cart.getProdNo() == basic.getProdNo()) {
                    // 상품정보 setting 메소드 분리
                    this.setCartProdInformation(cart, prod, isAdult, cartRequest.getAgentType());
                    this.setCartOption(cart, option, deleteOptCartList, itCart);

                    // 차등수량 부과시 차등수량배송비 금액 계산
                    if ("Y".equals(cart.getShip().getDiffYn())) {
                        cart.getShip().setDiffShipFee(diffShipFee(cart.getSalePriceQty(), cart.getShip().getDiffCount(), cart.getShip().getShipFee()));
                    }

                    // 제3자 동의를 위한 상품정보를 담는당
                    boolean isDupCondition = isDuplicateCondition(prod, conditionList);
                    if (!isDupCondition) {
                        Conditions conditions = new Conditions();
                        conditions.setTransType(basic.getTransType());
                        conditions.setPartnerId(basic.getPartnerId());
                        conditions.setPartnerNm(basic.getPartnerNm());
                        conditions.setShipMethod(ship.getShipMethod());

                        conditionList.add(conditions);
                    }
                }
            }

            // Option 우선순위별 정렬
            cart.getCartOption().sort(new OptionPriorityAsc());
        }

        /* 상품상태가 변경되어 조회가 안되는 상품정보는 장바구니에서 삭제처리를 한다. */
        // 옵션정보가 없는 상품 장바구니 삭제
        if (!CollectionUtils.isEmpty(deleteOptCartList)) {
            cartMapper.deleteMultiCartSeq(deleteOptCartList.get(0).getCartNo(), deleteOptCartList);
        }
        // 상품정보가 없는 상품 장바구니 삭제
        for (Cart deleteCart : deleteProdCartList) {
            cartMapper.deleteCartProdOption(deleteCart.getCartNo(), deleteCart.getProdNo(), deleteCart.getMid());
        }

        /* 주문서조회시 정보가 없는 상품번호/옵션번호에 대해서는 Exception 발생 후 장바구니로 이동한다. */
        if ("Y".equals(cartRequest.getSelectionYn())
                && (!deleteOptCartList.isEmpty() || !deleteProdCartList.isEmpty())
                && cartRequest.getSearchType() == SearchType.CART) {
            log.info(LogMarker.VALIDATION_FAIL, "삭제대상상품:{}, 삭제대상옵션:{}", deleteProdCartList, deleteOptCartList);
            throw new CartValidationException(CART_OPTION_VALIDATION_50403, CART_OPTION_VALIDATION_50403.getMessage());
        }

        List<OrderCoupon> items = cartDiscountFinder.getDirectDiscount(cartRequest, cartList);

        // 각 상품별로 즉시할인(상품,제휴) 정보를 넣어준다.
        cartList.forEach(cart -> {
            List<DiscountOrderGetDto> tempDiscountOrderGet = items.stream()
                .filter(p -> p.getProdNo() == cart.getProdNo() && p.getDirectProdList() != null)
                .flatMap(p -> p.getDirectProdList().stream())
                .collect(Collectors.toList());

            if (!tempDiscountOrderGet.isEmpty()) {
                cart.setDirectProdList(tempDiscountOrderGet);
            }
        });

        return CartProductSortCollection.create(prodList, cartList, conditionList);
    }

    private void setCartOption(Cart cart, Option option, List<Cart> deleteOptCartList, Iterator<Cart> itCart) {
        for (Iterator<CartOption> itCartOption = cart.getCartOption().iterator(); itCartOption.hasNext(); ) {
            CartOption cartOption = itCartOption.next();

            SelectedOption selectedOption = option.getSel().getSelectedOption(cartOption.getOptNo());
            cartOption.setSelectedOption(selectedOption);

            // 텍스트옵션 타이틀
            cartOption.setTextOption(option);
            cart.setTextOption(option, cartOption);

            // 옵션번호 미존재시 장바구니 DB에 옵션 삭제 및 노출리스트에서 제거
            if (selectedOption.isEmpty()) {
                Cart deleteOptCart = new Cart();
                deleteOptCart.setCartNo(cart.getCartNo());
                deleteOptCart.setCartSeq(cartOption.getCartSeq());

                deleteOptCartList.add(deleteOptCart);
                itCartOption.remove();
            }
        } // cartOption Loop End

        // 옵션이 모두 삭제된 경우 상품삭제
        if (CollectionUtils.isEmpty(cart.getCartOption())) {
            itCart.remove();
        }

        // 옵션상품에 대한 수량 합산
        long cartOptionQty = cart.getCartOption().stream()
            .mapToLong(CartOption::getQty)
            .sum();
        cart.setSalePriceQty(cartOptionQty);
    }

    private boolean isDuplicateCondition(Prod  prod, List<Conditions> conditionsList) {
        if (CollectionUtils.isEmpty(conditionsList)) {
            return false;
        }

        Basic basic = prod.getBasic();
        Ship ship = prod.getShip();
        for (Conditions con : conditionsList) {
            if (!basic.getPartnerId().equals(con.getPartnerId())
                || !basic.getTransType().equals(con.getTransType())) {
                continue;
            }

            String shipMethod = ship.getShipMethod();
            String conShipMethod = con.getShipMethod();

            if ((ShipMethod.PARCEL.getCode().equals(shipMethod) || ShipMethod.DIRECT.getCode().equals(shipMethod))
                && (ShipMethod.PARCEL.getCode().equals(conShipMethod) || ShipMethod.DIRECT.getCode().equals(conShipMethod))) {
                return true;
            }

            if ((ShipMethod.OVERSEA_PARCEL.getCode().equals(shipMethod) || ShipMethod.OVERSEA_DIRECT.getCode().equals(shipMethod))
                && (ShipMethod.OVERSEA_PARCEL.getCode().equals(conShipMethod) || ShipMethod.OVERSEA_DIRECT.getCode().equals(conShipMethod)) ) {
                return true;
            }
        }

        return false;
    }

    /**
     * 차등수량배송비 계산
     */
    private long diffShipFee(long originQty, int diffCount, long shipFee) {
        long diffQuota = originQty / diffCount;
        long diffRemain = originQty % diffCount;

        if (diffRemain == 0) {
            return (shipFee * diffQuota);
        } else {
            return shipFee + (shipFee * diffQuota);
        }
    }

    /**
     * stream 객체에서 중복제거용 Key 설정
     */
    private static <T> Predicate<T> distinctByKey(Function<? super T, ?> keyExtractor) {
        Map<Object, Boolean> seen = new ConcurrentHashMap<>();
        return t -> seen.putIfAbsent(keyExtractor.apply(t), Boolean.TRUE) == null;
    }

    /**
     * 장바구니 상품 정보 저장
     */
    private void setCartProdInformation(Cart cart, Prod prod, boolean isAdult, String agentType) {

        Basic basic = prod.getBasic();
        Sale sale = prod.getSale();
        Ship ship = prod.getShip();
        Partner partner = prod.getPartner();
        Etc etc = prod.getEtc();
        Option option = prod.getOption();
        Addition addition = prod.getAddition();
        List<MainImg> mainImgList = prod.getMainImgList();
        MartProdBranch martProdBranch = prod.getMartProdBranch();

        ThumbImg thumbImg;
        // 상품이미지가 없을경우 css 로 디폴트 이미지 노출.
        if (CollectionUtils.isEmpty(mainImgList)) {
            thumbImg = new ThumbImg();
        } else {
            thumbImg = mainImgList.get(0).getThumb();
        }

        /*
         * 노출되는 상품가격 기준은 조회시점 상품가격을 기준으로 변경함(2017.07.06)
         */
        cart.setSalePrice(prod.getSalePrice());
        cart.setProdSalePrice(prod.getSalePrice());             // 상품가격
        cart.setProdNm(basic.getProdNm());                      // 전시상품명
        cart.setSaleStatus(basic.getSaleStatus());              // 상품상태 (A:판매중, S:품절/판매중지, F:판매종료) (품절에 재고개수로직 개발예정)
        cart.setShip(ship);
        cart.setPartner(this.setDisplayPartnerInfo(partner));   // 파트너몰정보
        cart.setPartnerId(basic.getPartnerId());                // 파트너ID
        cart.setPartnerNm(basic.getPartnerNm());                // 파트너명
        cart.setLcateCd(basic.getLcateCd());                    // 카테고리 대
        cart.setMcateCd(basic.getMcateCd());                    // 카테고리 중
        cart.setScateCd(basic.getScateCd());                    // 카테고리 소
        cart.setDcateCd(basic.getDcateCd());                    // 카테고리 세
        cart.setOptYn(option.getSel().getOptUseYn());           // 옵션여부
        cart.setTxtOptYn(option.getTxt().getOptUseYn());        // 텍스트옵션여부
        cart.setImgUrl(thumbImg.getImgUrl());                   // 이미지경로
        cart.setAdultLimitYn(etc.getAdultLimitYn());            // 상품에 대한 성인 여부

        if (("M").equals(basic.getProdType())) {
            cart.setMartType(martProdBranch.getSellerMartType());   // 마트구분
            cart.setBranchUesYn(martProdBranch.getBranchUseYn());   // 지점사용여부
            cart.setActivePromotionKinds(martProdBranch.getActivePromotionKinds()); // 프로모션 유형 목록
        }

        // 성인 상품은 성인인증여부에 이미지 처리. agentType 에 따른 이미지 분기 처리
        if ("Y".equals(etc.getAdultLimitYn()) && !isAdult) {
            if (UserAgentType.APP.name().equals(agentType) || UserAgentType.MWEB.name().equals(agentType)) {
                cart.setImgUrl(Constants.PROD_ADULT_IMAGE_MOBILE);
            } else {
                cart.setImgUrl(Constants.PROD_ADULT_IMAGE_PC);
            }
        }
        cart.setDispYn(basic.getDispYn());                      // 노출여부(Y:노출,D:비노출-상세접근만가능,N:비노출-상세접근불가
        cart.setPurchaseLimitYn(sale.getPurchaseLimitYn());     // 1인당 구매제한 사용여부(Y:사용, N:미사용)
        cart.setPurchaseMinCount(sale.getPurchaseMinCount());   // 최소구매수량

        if ("Y".equals(sale.getPurchaseLimitYn())) {
            cart.setPurchaseLimitDuration(sale.getPurchaseLimitDuration());
            cart.setPurchaseLimitCount(sale.getPurchaseLimitCount());
            if (PurchaseLimitDurationType.PERIOD.getCode().equals(sale.getPurchaseLimitDuration())) {
                cart.setPurchaseLimitDay(sale.getPurchaseLimitDay());
            }
        }
        cart.setLocalLiquorYn(etc.getLocalLiquorYn());   //전통주 여부

        /* 문화비 소득공제 대상상품여부 체크*/
        if (addition.isIsbnAndValidCode()) {
            cart.setCultureCostProdFlag(true);
        }

        // 판매유형
        cart.setMallType(basic.getMallType());
        // 상품유형
        cart.setProdType(basic.getProdType());
        // 화면표시브랜드명
        cart.setDisplayBrandName(BrandNameType.getDisplayBrandName(basic.getBrandDispNm(),basic.getBrandNm(),basic.getBrandNmEng()));
        // 업체상품코드
        cart.setSellerProdCd(etc.getSellerProdCd());
    }

    /**
     * 파트너몰 노출 정보을 설정
     */
    private Partner setDisplayPartnerInfo(Partner partner) {

        if ("Y".equals(partner.getMallUseYn()) && StringUtils.hasText(partner.getMallNm())) {   // 파트너몰 사용 할 경우
            partner.setDisplayPartnerNm(partner.getMallNm());
        } else {
            partner.setDisplayPartnerNm(partner.getBusinessNm());
        }

        return partner;
    }

    /**
     * 옵션번호 기준으로 ASC 정렬
     */
    static class OptionPriorityAsc implements Comparator<CartOption> {
        @Override
        public int compare(CartOption o1, CartOption o2) {
            if (o1.getPriority() == null || o2.getPriority() == null) {
                return 0;
            }

            return o1.getPriority().compareTo(o2.getPriority());
        }
    }
}
