/*
 * Copyright 2017 Mikhail Lopatkin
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

package name.mlopatkin.bitbucket.api.rest;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * A single page of paginated bitbucket results.
 * <p>
 * See
 * <a href="https://developer.atlassian.com/bitbucket/api/2/reference/meta/pagination">Pagination
 * API doc</a>.
 *
 * @param <T> the type of the list elements
 */
class PaginatedList<T> {

    @SerializedName("values")
    private List<T> mValues;

    @SerializedName("next")
    private String mNext;

    @SerializedName("previous")
    private String mPrevious;

    public PaginatedList() {
    }

    public String getNextUrl() {
        return mNext;
    }

    public String getPreviousUrl() {
        return mPrevious;
    }

    public List<T> getValues() {
        return mValues;
    }
}
