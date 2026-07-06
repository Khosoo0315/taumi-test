/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package mn.mobicom.cib.helper;

import java.util.Map;

/**
 *
 * @author Developer
 */
public interface Convertable<T> {
    public T convert(Map<String, Object> options);
}
