/**
 * Copyright © 2016-2025 The Thingsboard Authors
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */
package me.kuuds.kactor.system;

/**
 * Exception thrown when actor service operations fail.
 * 
 * <p>This exception wraps errors that occur during:
 * <ul>
 *   <li>Actor service initialization</li>
 *   <li>Actor creation and registration</li>
 *   <li>Actor lifecycle management</li>
 *   <li>Supervision strategy handling</li>
 * </ul>
 */
public class ActorServiceException extends RuntimeException {

    public ActorServiceException(String message) {
        super(message);
    }

    public ActorServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
