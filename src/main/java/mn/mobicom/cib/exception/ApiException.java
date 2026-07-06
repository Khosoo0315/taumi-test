/* Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 * 
 *      http://www.apache.org/licenses/LICENSE-2.0
 * 
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package mn.mobicom.cib.exception;

import javax.ejb.ApplicationException;
import javax.ws.rs.core.Response.Status;
import mn.mobicom.cib.service.LocaleService.Message;

/**
 * @author Enkhbazar
 *
 */
@ApplicationException
public class ApiException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    public final static Integer UNAUTHORIZED = 1;
    public final static Integer NOT_FOUND = 2;
    public final static Integer INVALID_CLONE_RECORD = 3;
    public final static Integer INVALID_PRODUCTION_RECORD = 4;
    public final static Integer BAD_REQUEST = 5;
    public final static Integer INSUFFICIENT_ACCESS = 6;
    public final static Integer EXPIRED = 7;
    public final static Integer USED = 8;
    public final static Integer LIMIT_EXCEEDED = 9;
    public final static Integer NOT_ENOUGH_POINT = 10;
    public final static Integer INVALID_RATEPLAN = 11;
    public final static Integer INVALID_CUSTOMER = 12;
    public final static Integer OUT_OF_STOCK = 13;
    public final static Integer INVALID_PIN = 14;    // for pin check
    public final static Integer DEVICE_BLOCKED = 15; // for pin check
    public final static Integer UNKNOWN_DEVICE = 16; // for new device
    public final static Integer INVALID_OTP = 17;    // for new device
    public final static Integer CONFLICT = 18;
    public final static Integer BUNDLE_ALREADY_ACTIVATED = 19;

    public final static Integer BRANCH_QR_NOT_CREATED = 21; //for QR
    public final static Integer BRANCH_QR_CANCELLED = 22; //for QR
    public final static Integer BRANCH_QR_NOT_SCANNED = 23; //for QR
    public final static Integer BRANCH_QR_ALREADY_SCANNED = 24; //for QR

    public final static Integer CAPTCHA = 30;
    public final static Integer ACCESS_TOKEN_MISMATCH = 31;

    public final static Integer UPDATE_OFFERED = 995;
    public final static Integer ACCOUNT_LOCKED = 996;
    public final static Integer TOO_MANY_REQUEST = 997;
    public final static Integer BAD_GATEWAY = 998;
    public final static Integer INTERNAL_ERROR = 999;

    private final Integer status;
    private final Integer code;
    private final Message msg;

    private Object result;

    /**
     *
     * @param status
     * @param code
     * @param message
     * @deprecated solioroi
     */
    @Deprecated
    public ApiException(Status status, Integer code, String message) {
        super(message);
        this.status = status.getStatusCode();
        this.code = code;
        this.msg = new Message(message);
    }

    public ApiException(Integer httpStatus, Integer code, Message msg) {
        this.status = httpStatus;
        this.code = code;
        this.msg = msg;
    }

    public ApiException(Status status, Integer code, Message message) {
        super(message.value);
        this.status = status.getStatusCode();
        this.code = code;
        this.msg = message;
    }

    public ApiException(Integer httpStatus, Integer code, Message msg, Throwable cause) {
        super(msg.value, cause);
        this.status = httpStatus;
        this.code = code;
        this.msg = msg;
    }

    public ApiException(Status status, Integer code, Message message, Throwable cause) {
        super(message.value, cause);
        this.status = status.getStatusCode();
        this.code = code;
        this.msg = message;
    }

    public Integer getStatus() {
        return status;
    }

    public Integer getCode() {
        return code;
    }

    public Message getMsg() {
        return msg;
    }

    public Object getResult() {
        return result;
    }

    public void setResult(Object result) {
        this.result = result;
    }
}
