/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.helper;

import javax.ejb.ApplicationException;

/**
 *
 * @author Developer
 */
@ApplicationException
public class ExceptionWrapper extends Exception {
    public ExceptionWrapper(Throwable cause) {
        super(cause);
    }    
}
